package io.github.duckduckgoose;

import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.ExtendViewport;
import com.badlogic.gdx.utils.viewport.FitViewport;
import io.github.duckduckgoose.collision.CollisionHandler;
import io.github.duckduckgoose.entities.Goose;
import io.github.duckduckgoose.entities.Player;
import io.github.duckduckgoose.events.EventsHandler;
import io.github.duckduckgoose.items.*;
import io.github.duckduckgoose.mapping.GameMap;
import io.github.duckduckgoose.ui.GameHUD;
import io.github.duckduckgoose.utils.GlobalVariables;
import io.github.duckduckgoose.utils.ItemStack;
import io.github.duckduckgoose.utils.Leaderboard;

import java.util.ArrayList;
import java.util.Random;

/**
 * The main class for the game where it is run and rendered.
 * Contains main gameplay mechanics and helpful UI.
 */
public class Main extends ApplicationAdapter {
    ShapeRenderer shape;
    GameMap gameMap;
    OrthographicCamera uiCamera;
    OrthographicCamera camera;
    FitViewport viewport;
    private float deltaTime;
    private boolean playerDead = false;
    private boolean playerWon = false;
    private boolean timeUp = false;
    private int finalScore = 0;
    private Leaderboard leaderboard;
    private boolean enteringName = false;
    private String playerName = "";
    private static final int maxNameLength = 10;

    Player player;
    ArrayList<Goose> geese = new ArrayList<>();
    ArrayList<AbstractItem> pickableItems = new ArrayList<>();

    CollisionHandler collisionHandler;
    EventsHandler eventsHandler;

    Vector2 spawn;
    SpriteBatch batch;

    Random random = new Random();

    // TargetX and TargetY are for camera
    float targetX; float targetY;

    private GameHUD gameHud;
    private Stage stage;

    public Vector2 randomGooseSpawn() { return gameMap.getGeeseSpawn().get(random.nextInt(gameMap.getGeeseSpawn().size())); }

    /**
     * The create function is part of the boilerplate for LibGDX projects.
     * Anything that needs to be instantiated is here
     */
    @Override
    public void create () {

        // Initialise the UI Camera
        uiCamera = new OrthographicCamera();
        uiCamera.setToOrtho(false, Gdx.graphics.getWidth(), Gdx.graphics.getHeight());

        // Create the map
        camera = new OrthographicCamera();
        viewport = new FitViewport(20, 12, camera);
        batch = new SpriteBatch();
        shape = new ShapeRenderer();
        shape.setAutoShapeType(true); //lets the arrowhead switch to lines to draw its ring

        // Create the controls UI
        stage = new Stage(new ExtendViewport(Gdx.graphics.getWidth(), Gdx.graphics.getHeight()));

        Gdx.input.setInputProcessor(stage);

        // Setting up before starting game
        if (gameMap != null) {
            gameMap.dispose();
        } gameMap = new GameMap(GlobalVariables.mapPath);

        spawn = gameMap.getPlayerSpawn();
        player = new Player(spawn.x, spawn.y);
        gameHud = new GameHUD(stage, player.getHotbar().getTable());
        leaderboard = new Leaderboard();

        startGame();
    }

    /**
     * Establishes what happens once the player starts the game
     */
    public void startGame() {

        // Parameter order is : x, y, size, health

        // Initialise the items in the hotbar
        player.pickUpItem(new EnergyDrink(0,0));
        player.pickUpStack(new ItemStack(new BirdSeeds(0,0), GlobalVariables.geeseQuantity * 2 + 12));
        player.pickUpStack(new ItemStack(new Donut(0, 0), 2));
        player.pickUpItem(new Toast(0, 0));
        player.pickUpItem(new WaterBottle(0, 0));

        // Instantiating geese
        geese.clear();
        for (int i = 0; i < GlobalVariables.geeseQuantity; i++) {
            // Parameter order is : x, y
            Vector2 gooseSpawn = randomGooseSpawn();
            geese.add(
                    new Goose(gooseSpawn.x, gooseSpawn.y)
            );
        }

        //spade spawns where it's placed in tiled, the arrowhead stays buried until it's dug up
        Vector2 spadeSpawn = gameMap.getSpadeSpawn();
        pickableItems.add(
                new Spade(spadeSpawn.x, spadeSpawn.y, gameMap.getDigSpot())
        );

        for (Vector2 potatoSpawn : gameMap.getPotatoSpawns()) {
            pickableItems.add(new Potato(potatoSpawn.x, potatoSpawn.y));
        }

        for (Vector2 bellSpawn : gameMap.getBellSpawns()) {
            pickableItems.add(new Bell(bellSpawn.x, bellSpawn.y));
        }

        for (Vector2 footballSpawn : gameMap.getFootballSpawns()) {
            pickableItems.add(new Football(footballSpawn.x, footballSpawn.y));
        }

        // Once everythings been instantiated we can create a collision handler and events handler
        collisionHandler = new CollisionHandler(gameMap.getWalls(), geese, player, pickableItems, gameHud);
        eventsHandler = new EventsHandler(player.getDroppedSeeds(), geese, gameMap.getGooseStampede(),
                                        gameMap.getStatue(), gameMap.getLakeCurse(), player.getEffectsHandler(), gameHud);
    }

    /**
     * The render function is part of the boilerplate as well,
     * This acts as our game loop.
     */
    @Override
    public void render () {

        deltaTime = Gdx.graphics.getDeltaTime();
        gameHud.tickCooldown(deltaTime);

        // Updating Camera
        targetX = player.getX(); targetY = player.getY();
        // using linear interpolation to add some smooth factor to the tracking = Gdx.graphics.getDeltaTime();
        float smooth = 1f - (float) Math.pow(1f - GlobalVariables.lerpFactor, deltaTime * 60f);
        camera.position.x = MathUtils.lerp(camera.position.x, targetX, smooth);
        camera.position.y = MathUtils.lerp(camera.position.y, targetY, smooth);

        float halfWidth = camera.viewportWidth / 2;
        float halfHeight = camera.viewportHeight / 2;

        camera.position.x =  MathUtils.clamp(camera.position.x, halfWidth, gameMap.getWidth() - halfWidth);
        camera.position.y = MathUtils.clamp(camera.position.y, halfHeight, gameMap.getHeight() - halfHeight);
        camera.update();

        ScreenUtils.clear(0, 0, 0, 1);

        // ----

        shape.setProjectionMatrix(uiCamera.combined);
        batch.setProjectionMatrix(camera.combined);
        gameMap.renderBelow(camera);

        // Check from the HUD if player pressed on the start button
        if (gameHud.isGameStarted()) {

            batch.begin();

            //nothing updates once the game has ended
            if (!playerDead && !playerWon && !timeUp) {
                collisionHandler.update();
                eventsHandler.update(deltaTime);

                //For aiming the water bottle
                //unproject converts the mouse position on the screen to a position in the game world
                Vector3 mouse = camera.unproject(new Vector3(Gdx.input.getX(), Gdx.input.getY(), 0));
                player.setAimTarget(mouse.x, mouse.y);

                player.update(deltaTime);

                //runs every frame, moves the water droplets and checks if they've hit a goose
                player.getHotbar().updateItems(deltaTime, geese);

                //removes dead geese from the game
                //loops backwards so removing a goose doesn't skip the next one
                for (int i = geese.size() - 1; i >= 0; i--) {
                    Goose goose = geese.get(i);
                    if (goose.isDead()) {
                        gameHud.addScore(goose.getKillPoints());
                        goose.dispose();
                        geese.remove(i);
                    }
                }

                updateItems();
                player.getHotbar().renderItems(batch); //drawn before the geese so the ball is underneath them
                player.draw(batch);
                updateGeese();

                if (player.getHealth() <= 0) {
                    playerDead = true;
                    calculateFinalScore(false); //no time bonus if you die
                    gameHud.showEndScreen("You died!", Color.RED, "The geese got you", finalScore);
                }
                else if (checkWin()) {
                    playerWon = true;
                    calculateFinalScore(true);
                    gameHud.showEndScreen("You win!", Color.GREEN, "You fed all the geese!", finalScore);
                }
                else if (gameHud.tickTimer(deltaTime)) {
                    timeUp = true;
                    calculateFinalScore(true);
                    gameHud.showEndScreen("Time's up!", Color.GREEN, "You survived the geese!", finalScore);
                }
            }
            else {
                //still draws the player and geese where they were so the screen doesn't go blank
                player.draw(batch);
                for (Goose goose : geese) {
                    goose.draw(batch);
                }
                gameHud.hideEventCountdown(); //stops an event countdown being stuck on the end screen

                if (enteringName) {
                    typeName();
                }
                //you can only restart once you've finished typing your name
                else if (Gdx.input.isKeyJustPressed(Input.Keys.SPACE)) {
                    resetGame();
                }
            }

            batch.end();
            gameMap.renderAbove(camera);

            //rendering the water droplets, uses the game camera so they're drawn in the right place on the map
            shape.setProjectionMatrix(camera.combined);
            shape.begin(ShapeRenderer.ShapeType.Filled);
            player.getHotbar().renderItems(shape);
            shape.end();

            // Healthbar
            shape.setProjectionMatrix(uiCamera.combined);
            shape.begin(ShapeRenderer.ShapeType.Filled);
            displayHealthBar(shape);
            shape.end();
        }

        stage.getViewport().apply();
        stage.act();
        stage.draw();

    }


    @Override
    public void resize(int width, int height) {

        viewport.update(width, height);
        uiCamera.setToOrtho(false, width, height);
        stage.getViewport().update(width, height, true);
    }

    @Override
    public void dispose() {
        stage.dispose();
        gameHud.dispose();
        gameMap.dispose();
    }

    // Custom methods here

    /**
     * Displays the health bar at the top of the screen.
     *
     * @param shape the shape of the health bar
     */
    public void displayHealthBar(ShapeRenderer shape) {
        shape.setColor(Color.RED);
        shape.rect(0, Gdx.graphics.getHeight()-20, player.getHealth(), 20);
    }

    /**
     * Updates the state of the geese based on player and seed positions
     */
    public void updateGeese() {
        for (Goose goose : geese) {
            goose.update(player, player.getDroppedSeeds(), deltaTime);
            goose.draw(batch);
        }
    }

    /**
     * Checks whether all the geese have been fed.
     *
     * @return the state of whether all geese are fed
     */
    public boolean checkWin() {

        for (Goose goose : geese) {
            if (goose.isChasing()) {
                return false;
            }
        } return true;
    }

    //works out the final score once the game ends, and asks for a name if it made the leaderboard
    private void calculateFinalScore(boolean addTimeBonus) {
        finalScore = gameHud.getScore();
        if (addTimeBonus) {
            finalScore += (int) gameHud.getTimeRemaining();
        }

        if (leaderboard.isHighScore(finalScore)) {
            enteringName = true;
            playerName = "";
            gameHud.showNameEntry(playerName);
        }
        else {
            gameHud.showLeaderboard(leaderboard.getEntries());
        }
    }

    //lets the player type their name with the letter keys, backspace deletes a letter and enter saves it
    private void typeName() {
        //checks every letter key from A to Z, Input.Keys numbers them one after another
        for (int key = Input.Keys.A; key <= Input.Keys.Z; key++) {
            if (Gdx.input.isKeyJustPressed(key) && playerName.length() < maxNameLength) {
                playerName += Input.Keys.toString(key);
            }
        }

        if (Gdx.input.isKeyJustPressed(Input.Keys.BACKSPACE) && playerName.length() > 0) {
            playerName = playerName.substring(0, playerName.length() - 1);
        }
        gameHud.showNameEntry(playerName);

        if (Gdx.input.isKeyJustPressed(Input.Keys.ENTER)) {
            if (playerName.isEmpty()) {
                playerName = "ANON";
            }
            leaderboard.addScore(playerName, finalScore);
            enteringName = false;
            gameHud.showLeaderboard(leaderboard.getEntries());
        }
    }



    /**
     * Used to update items that can be picked up + bird seeds
     */
    public void updateItems() {

        for (AbstractItem item : pickableItems) {
            item.update(deltaTime, player);
            item.draw(batch);
        }

        for (BirdSeeds seeds : player.getDroppedSeeds()) {
            seeds.update(deltaTime, player);
            seeds.draw(batch);
        }
    }



    /**
     * Reset game ensures that the same player object can be reused per restart
     */
    private void resetGame() {
        playerDead = false;
        playerWon = false;
        timeUp = false;
        enteringName = false;
        playerName = "";

        player.resetHealth();
        player.getDroppedSeeds().clear();
        player.resetHotbar(); //otherwise startGame adds seeds on top of the leftover ones
        pickableItems.clear(); //otherwise another spade is added every restart
        GlobalVariables.playerSpeedMultiplier = GlobalVariables.defaultSpeedMultiplier; //in case you died with the speed boost on

        gameHud.reset();
        gameHud.hideEventCountdown();

        player.setX(spawn.x);
        player.setY(spawn.y);
        startGame();
    }
}