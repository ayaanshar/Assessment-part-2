package io.github.duckduckgoose.utils;

import io.github.duckduckgoose.items.AbstractItem;

import java.util.Arrays;

/**
 * Creates a stack which items for the hotbar are 'pushed to' and 'pulled from' accordingly
 */
public class ItemArrayStack {
    private ItemStack[] items;
    private int head;
    private int tail;
    private int size;

    public int getSize() {
        return size;
    }

    public AbstractItem getItem(int index) {
        if (index < items.length && index >= 0) {
            if (items[index] != null) {
                return items[index].getItem();
            }
        } return null;
    }

    public int getCount(int index) {
        if (index < items.length && index >= 0) {
            if (items[index] != null) {
                return items[index].getCount();
            }
        } return 0;
    }

    public boolean isEmpty() {
        return getSize() == 0;
    }

    /**
     * Creates the basic structure of a stack
     *
     * @param arraySize the size of the array
     */
    public ItemArrayStack(int arraySize) {
        this.items = new ItemStack[arraySize];
        this.head = 0;
        this.tail = 0;
        this.size = 0;
    }

    public void addItem(AbstractItem item) {

        // First check if there is an item stack that already exists
        for (int i = 0; i < items.length; i++) {
            if (items[i] != null) {
                if (item.getName().equals(items[i].getItemName())) {
                    items[i].addItem(1);
                    return;
                }
            }
        }
        // If not, we add it to a null slot in the hotbar
        for (int i = 0; i < items.length; i++) {
            if (items[i] == null) {
                items[i] = new ItemStack(item, 1);
                return;
            }
        }
    }

    /**
     * Adds an item to the item stack.
     *
     * @param itemStack a specific stack item.
     */
    public void addItemStack(ItemStack itemStack) {
        // First check if there is an item stack that already exists
        for (int i = 0; i < items.length; i++) {
            if (items[i] != null) {
                if (itemStack.getItemName().equals(items[i].getItemName())) {
                    items[i].addItem(itemStack.getCount());
                    return;
                }
            }
        }
        // If not, we add it to a null slot in the hotbar
        for (int i = 0; i < items.length; i++) {
            if (items[i] == null) {
                items[i] = itemStack;
                return;
            }
        }
    }

    /**
     * Removes an item from the stack.
     *
     * @param index the hotbar position to remove.
     */
    public void removeItem(int index) {
        items[index].removeItem();
        if (items[index].getCount() == 0) {
            items[index] = null;
        }
        size--;
    }

    //puts a different item in the same slot, used when the spade turns into the arrowhead
    public void replaceItem(int index, AbstractItem item) {
        items[index] = new ItemStack(item, 1);
    }

    //returns true if there's a free slot, or a stack of the same item to add to
    public boolean hasSpaceFor(String itemName) {
        for (ItemStack itemStack : items) {
            if (itemStack == null || itemStack.getItemName().equals(itemName)) {
                return true;
            }
        }
        return false;
    }

    //arrays can't change size, so this copies everything into one that's 1 bigger
    public void expand() {
        items = Arrays.copyOf(items, items.length + 1);
    }
}
