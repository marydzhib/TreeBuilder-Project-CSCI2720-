package datastructures;

/**
 * TODO:
 *  1. This file is a placeholder using basic BST logic.
 *  2. You must modify it to implement Red-Black properties:
 *     - color fields (red/black)
 *     - sentinel (NIL) usage
 *     - re-balancing with rotations (including color flips)
 *  3. Implement the 'usePredecessorForDelete' toggle
 *     for handling two-children deletion.
 * TODO: Throughout your implementation, make sure you handle the NIL
 *  sentinel node (instead of null) in all tree operations.
 */
public class RedBlackTree<T extends Comparable<T>> implements TreeInterface<T> {

    // TODO: Node class must contain 'boolean color'
    // and possibly a parent pointer if you need it
    private RBNode<T> root;
    // Use a sentinel node for NIL (instead of 'null'):
    private final RBNode<T> NIL;
    private boolean usePredecessorForDelete = false;

    @Override
    public String toString() {
        return "Red-Black Tree";
    }

    public RedBlackTree() {
        // Initialize the sentinel NIL node

        NIL = new RBNode<>(null);
            // TODO: Note -- Value in a NIL node is always n

        // Make it black and have it point to itself for left, right, parent
        NIL.setColor(RBNode.BLACK);
        NIL.nil = true;

        // Sentinel's children and parent point to itself
        NIL.setLeft(NIL);
        NIL.setRight(NIL);
        NIL.setParent(NIL);

        // Start the tree empty, so root = NIL
        root = NIL;
    }


    /**
     * Allows users to set whether
     * predecessor or successor is used for deletion replacement.
     */
    public void setUsePredecessorForDelete(boolean usePredecessor) {
        this.usePredecessorForDelete = usePredecessor;
    }


    @Override
    public void insert(T value) {
        if (value == null) return;
        if (contains(value)) return;

        RBNode<T> newNode = new RBNode<>(value);
        newNode.setLeft(NIL);
        newNode.setRight(NIL);
        newNode.setColor(RBNode.RED);
        root = bstInsert(root, newNode);
        fixInsert(newNode);
//        RBNode<T> newNode = new RBNode<>(value);
//
//        // TODO: Insert as a BST, then apply Red-Black fix-ups
//        // (color new node red, check for property violations, rotate/recolor as needed)
//        // Value in a NIL node is always null
//        if (value == null) return;
//        // TODO: Insert as a BST, then apply Red-Black fix-ups:
//        // - Color the new node red.
//        // - Check for property violations.
//        // - Perform rotations and recoloring as needed.
//        root = bstInsert(root, newNode);
//        // TODO: After standard BST insert, call a fix-up method:
//        // fixInsert(...);
    }
    private RBNode<T> bstInsert(RBNode<T> current, RBNode<T> node) {
        if (current == NIL) {
            node.setParent(NIL);
            return node;
        }
        if (node.getData().compareTo(current.getData()) < 0) {
            current.setLeft(bstInsert((RBNode<T>) current.getLeft(), node));
            current.getLeft().setParent(current);
        } else {
            current.setRight(bstInsert((RBNode<T>) current.getRight(), node));
            current.getRight().setParent(current);
        }
        return current;
    }
    private void fixInsert(RBNode<T> node) {
        while (((RBNode<T>) node.getParent()).isRed()) {
            RBNode<T> parent = (RBNode<T>) node.getParent();
            RBNode<T> grandparent = (RBNode<T>) parent.getParent();
            boolean isLeft = (parent == grandparent.getLeft());

            RBNode<T> uncle = isLeft ? (RBNode<T>) grandparent.getRight() : (RBNode<T>) grandparent.getLeft();

            if (uncle.isRed()) {
                parent.setColor(RBNode.BLACK);
                uncle.setColor(RBNode.BLACK);
                grandparent.setColor(RBNode.RED);
                node = grandparent;
            } else {
                if (isLeft && node == parent.getRight()) {
                    node = parent;
                    leftRotate(node);
                } else if (!isLeft && node == parent.getLeft()) {
                    node = parent;
                    rightRotate(node);
                }

                parent = (RBNode<T>) node.getParent();
                grandparent = (RBNode<T>) parent.getParent();

                parent.setColor(RBNode.BLACK);
                grandparent.setColor(RBNode.RED);
                if (isLeft) {
                    rightRotate(grandparent);
                } else {
                    leftRotate(grandparent);
                }
            }
        }
        root.setColor(RBNode.BLACK);
    }

    /**
     * Example placeholder method that mimics BST insertion.
     * TODO: Replace with proper RB insert logic.
     */

    @Override
    public void delete(T value) {
        // TODO: Use BST logic to find node, then apply
        //root = deleteNode(root, value);
        // TODO: Then Apply Red-Black deletion fix-ups for color/rotation
        RBNode<T> node = root;
        while (node != NIL && !node.getData().equals(value)) {
            if (value.compareTo(node.getData()) < 0) {
                node = (RBNode<T>) node.getLeft();
            } else {
                node = (RBNode<T>) node.getRight();
            }
        }
        if (node == NIL) return;

        RBNode<T> y = node;
        RBNode<T> x;
        boolean yOriginalColor = y.isRed();

        if (node.getLeft() == NIL) {
            x = (RBNode<T>) node.getRight();
            transplant(node, (RBNode<T>) node.getRight());
        } else if (node.getRight() == NIL) {
            x = (RBNode<T>) node.getLeft();
            transplant(node, (RBNode<T>) node.getLeft());
        } else {
            RBNode<T> replacement = usePredecessorForDelete ? findMax((RBNode<T>) node.getLeft()) : findMin((RBNode<T>) node.getRight());
            yOriginalColor = replacement.isRed();
            x = (RBNode<T>) (replacement.getRight() != NIL ? replacement.getRight() : replacement.getLeft());
            if (replacement.getParent() == node) {
                x.setParent(replacement);
            } else {
                transplant(replacement, (RBNode<T>) replacement.getRight());
                replacement.setRight(node.getRight());
                replacement.getRight().setParent(replacement);
            }
            transplant(node, replacement);
            replacement.setLeft(node.getLeft());
            replacement.getLeft().setParent(replacement);
            replacement.setColor(node.getColor());
        }
        if (!yOriginalColor) fixDelete(x);
    }

    private void transplant(RBNode<T> u, RBNode<T> v) {
        if (u.getParent() == NIL) root = v;
        else if (u == u.getParent().getLeft()) u.getParent().setLeft(v);
        else u.getParent().setRight(v);
        v.setParent(u.getParent());
    }

    private void fixDelete(RBNode<T> x) {
        while (x != root && !x.isRed()) {
            if (x == x.getParent().getLeft()) {
                RBNode<T> w = (RBNode<T>) x.getParent().getRight();
                if (w.isRed()) {
                    w.setColor(RBNode.BLACK);
                    ((RBNode<T>)x.getParent()).setColor(RBNode.RED);
                    leftRotate((RBNode<T>) x.getParent());
                    w = (RBNode<T>) x.getParent().getRight();
                }
                if (!((RBNode<T>) w.getLeft()).isRed() && !((RBNode<T>) w.getRight()).isRed()) {
                    w.setColor(RBNode.RED);
                    x = (RBNode<T>) x.getParent();
                } else {
                    if (!((RBNode<T>)w.getRight()).isRed()) {
                        ((RBNode<T>)w.getLeft()).setColor(RBNode.BLACK);
                        w.setColor(RBNode.RED);
                        rightRotate(w);
                        w = (RBNode<T>) x.getParent().getRight();
                    }
                    w.setColor(((RBNode<T>) x.getParent()).isRed());
                    ((RBNode<T>)x.getParent()).setColor(RBNode.BLACK);
                    ((RBNode<T>)w.getRight()).setColor(RBNode.BLACK);
                    leftRotate((RBNode<T>) x.getParent());
                    x = root;
                }
            } else {
                RBNode<T> w = (RBNode<T>) x.getParent().getLeft();
                if (w.isRed()) {
                    w.setColor(RBNode.BLACK);
                    ((RBNode<T>) x.getParent()).setColor(RBNode.RED);
                    rightRotate((RBNode<T>) x.getParent());
                    w = (RBNode<T>) x.getParent().getLeft();
                }
                if (!((RBNode<T>) w.getRight()).isRed() && !((RBNode<T>) w.getLeft()).isRed()) {
                    w.setColor(RBNode.RED);
                    x = (RBNode<T>) x.getParent();
                } else {
                    if (!((RBNode<T>) w.getLeft()).isRed()) {
                        ((RBNode<T>) w.getRight()).setColor(RBNode.BLACK);
                        w.setColor(RBNode.RED);
                        leftRotate(w);
                        w = (RBNode<T>) x.getParent().getLeft();
                    }
                    w.setColor(((RBNode<T>) x.getParent()).isRed());
                    ((RBNode<T>) x.getParent()).setColor(RBNode.BLACK);
                    ((RBNode<T>) w.getLeft()).setColor(RBNode.BLACK);
                    rightRotate((RBNode<T>) x.getParent());
                    x = root;
                }
            }
        }
        x.setColor(RBNode.BLACK);
    }


    @Override
    public boolean contains(T value) {
        RBNode<T> current = root;
        while (current != NIL) {
            int cmp = value.compareTo(current.getData());
            if (cmp == 0) return true;
            current = (cmp < 0) ? (RBNode<T>) current.getLeft() : (RBNode<T>) current.getRight();
        }
        return false;    }

    private boolean containsNode(RBNode<T> node, T value) {
        // TODO: Note in RB we use NIL the sentinel for 'null'
        if (node == NIL) {
            return false;
        }
        int cmp = value.compareTo(node.getData());
        if (cmp == 0) {
            return true;
        } else if (cmp < 0) {
            return containsNode((RBNode<T>) node.getLeft(), value);
        } else {
            return containsNode((RBNode<T>) node.getRight(), value);
        }
    }

    @Override
    public TreeNode<T> getRoot() {
        return root;
    }

    private RBNode<T> findMin(RBNode<T> node) {
        // TODO: Note in RB we use NIL the sentinel for 'null'
        while (node.getLeft() != NIL) {
            node = (RBNode<T>) node.getLeft();
        }
        return node;
    }
    private RBNode<T> findMax(RBNode<T> node) {
        while (node.getRight() != NIL) node = (RBNode<T>) node.getRight();
        return node;
    }

    private void leftRotate(RBNode<T> x) {
        RBNode<T> y = (RBNode<T>) x.getRight();
        x.setRight(y.getLeft());
        if (y.getLeft() != NIL) y.getLeft().setParent(x);
        y.setParent(x.getParent());

        if (x.getParent() == NIL) root = y;
        else if (x == x.getParent().getLeft()) x.getParent().setLeft(y);
        else x.getParent().setRight(y);

        y.setLeft(x);
        x.setParent(y);
    }

    private void rightRotate(RBNode<T> y) {
        RBNode<T> x = (RBNode<T>) y.getLeft();
        y.setLeft(x.getRight());
        if (x.getRight() != NIL) x.getRight().setParent(y);
        x.setParent(y.getParent());

        if (y.getParent() == NIL) root = x;
        else if (y == y.getParent().getLeft()) y.getParent().setLeft(x);
        else y.getParent().setRight(x);

        x.setRight(y);
        y.setParent(x);
    }

}