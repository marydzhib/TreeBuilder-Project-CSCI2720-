package datastructures;

/**
 * A minimal node class for any binary tree.
 */
public class TreeNode<T extends Comparable<T>> {
    public T data;
    public TreeNode<T> left, right, parent;
    protected boolean nil = false; // false by default

    public TreeNode(T data) {
        this.data = data;
    }

    public boolean isNil() {
        return nil;
    }

    // Getters/Setters
    public T getData() { return data; }
    public void setData(T data) { this.data = data; }

    public TreeNode<T> getLeft()  { return left; }
    public TreeNode<T> getRight() { return right; }
    public TreeNode<T> getParent(){ return parent; }

//    public void setLeft(TreeNode<T> left)   { this.left = left; }
//    public void setRight(TreeNode<T> right) { this.right = right; }
public void setLeft(TreeNode<T> left) {
    this.left = left;
    if (left != null) {
        left.parent = this;
    }
}

    public void setRight(TreeNode<T> right) {
        this.right = right;
        if (right != null) {
            right.parent = this;
        }
    }

    public void setParent(TreeNode<T> parent) { this.parent = parent; }
}