package datastructures;

public class AVLTree<T extends Comparable<T>> implements TreeInterface<T> {

    private AVLNode<T> root;
    private boolean usePredecessorForDelete = false;

    @Override
    public String toString() {
        return "AVL Tree";
    }

    public void setUsePredecessorForDelete(boolean usePredecessor) {
        this.usePredecessorForDelete = usePredecessor;
    }

    @Override
    public void insert(T value) {
        root = insertBST(root, value);
    }

    private AVLNode<T> insertBST(AVLNode<T> node, T value) {
        if (node == null) {
            return new AVLNode<>(value);
        }

        if (value.compareTo(node.getData()) < 0) {
            node.setLeft(insertBST((AVLNode<T>) node.getLeft(), value));
            node.getLeft().setParent(node);
        } else if (value.compareTo(node.getData()) > 0) {
            node.setRight(insertBST((AVLNode<T>) node.getRight(), value));
            node.getRight().setParent(node);
        }

        updateHeight(node);
        return balanceNode(node);
    }

    @Override
    public void delete(T value) {
        root = deleteNode(root, value);
    }

    private AVLNode<T> deleteNode(AVLNode<T> node, T value) {
        if (node == null) return null;

        int cmp = value.compareTo(node.getData());
        if (cmp < 0) {
            node.setLeft(deleteNode((AVLNode<T>) node.getLeft(), value));
            if (node.getLeft() != null) node.getLeft().setParent(node);
        } else if (cmp > 0) {
            node.setRight(deleteNode((AVLNode<T>) node.getRight(), value));
            if (node.getRight() != null) node.getRight().setParent(node);
        } else {
            if (node.getLeft() == null || node.getRight() == null) {
                AVLNode<T> child = (AVLNode<T>) (node.getLeft() != null ? node.getLeft() : node.getRight());
                if (child != null) child.setParent(node.getParent());
                return child;
            } else {
                if (usePredecessorForDelete) {
                    AVLNode<T> pred = findMax((AVLNode<T>) node.getLeft());
                    node.setData(pred.getData());
                    node.setLeft(deleteNode((AVLNode<T>) node.getLeft(), pred.getData()));
                    if (node.getLeft() != null) node.getLeft().setParent(node);
                } else {
                    AVLNode<T> succ = findMin((AVLNode<T>) node.getRight());
                    node.setData(succ.getData());
                    node.setRight(deleteNode((AVLNode<T>) node.getRight(), succ.getData()));
                    if (node.getRight() != null) node.getRight().setParent(node);
                }
            }
        }

        updateHeight(node);
        return balanceNode(node);
    }

    @Override
    public boolean contains(T value) {
        return containsNode(root, value);
    }

    private boolean containsNode(AVLNode<T> node, T value) {
        if (node == null) return false;
        int cmp = value.compareTo(node.getData());
        if (cmp == 0) return true;
        if (cmp < 0) return containsNode((AVLNode<T>) node.getLeft(), value);
        return containsNode((AVLNode<T>) node.getRight(), value);
    }

    @Override
    public TreeNode<T> getRoot() {
        return root;
    }

    private void updateHeight(AVLNode<T> node) {
        int left = (node.getLeft() == null) ? -1 : ((AVLNode<T>) node.getLeft()).getHeight();
        int right = (node.getRight() == null) ? -1 : ((AVLNode<T>) node.getRight()).getHeight();
        node.setHeight(1 + Math.max(left, right));
    }

    private int getBalanceFactor(AVLNode<T> node) {
        int left = (node.getLeft() == null) ? -1 : ((AVLNode<T>) node.getLeft()).getHeight();
        int right = (node.getRight() == null) ? -1 : ((AVLNode<T>) node.getRight()).getHeight();
        return left - right;
    }

    private AVLNode<T> rotateRight(AVLNode<T> y) {
        //System.out.println("Right rotation at: " + y.getData());
        AVLNode<T> x = (AVLNode<T>) y.getLeft();
        AVLNode<T> T2 = (AVLNode<T>) x.getRight();

        x.setRight(y);
        y.setLeft(T2);

        if (T2 != null) T2.setParent(y);
        x.setParent(y.getParent());
        y.setParent(x);

        updateHeight(y);
        updateHeight(x);

        return x;
    }

    private AVLNode<T> rotateLeft(AVLNode<T> x) {
        //System.out.println("Left rotation at: " + x.getData());
        AVLNode<T> y = (AVLNode<T>) x.getRight();
        AVLNode<T> T2 = (AVLNode<T>) y.getLeft();

        y.setLeft(x);
        x.setRight(T2);

        if (T2 != null) T2.setParent(x);
        y.setParent(x.getParent());
        x.setParent(y);

        updateHeight(x);
        updateHeight(y);

        return y;
    }

    private AVLNode<T> balanceNode(AVLNode<T> node) {
        int balance = getBalanceFactor(node);

        if (balance > 1) {
            if (getBalanceFactor((AVLNode<T>) node.getLeft()) < 0) {
                node.setLeft(rotateLeft((AVLNode<T>) node.getLeft()));
            }
            return rotateRight(node);
        }

        if (balance < -1) {
            if (getBalanceFactor((AVLNode<T>) node.getRight()) > 0) {
                node.setRight(rotateRight((AVLNode<T>) node.getRight()));
            }
            return rotateLeft(node);
        }

        return node;
    }

    private AVLNode<T> findMin(AVLNode<T> node) {
        while (node.getLeft() != null) {
            node = (AVLNode<T>) node.getLeft();
        }
        return node;
    }

    private AVLNode<T> findMax(AVLNode<T> node) {
        while (node.getRight() != null) {
            node = (AVLNode<T>) node.getRight();
        }
        return node;
    }
}
