import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import java.util.Queue;

public class RedBlackTree {

    private static class Node {
        int value;
        boolean red;
        Node left;
        Node right;
        Node parent;

        Node(int value, boolean red, Node left, Node right, Node parent) {
            this.value = value;
            this.red = red;
            this.left = left;
            this.right = right;
            this.parent = parent;
        }
    }

    private final Node NIL;
    private Node root;
    private int size;

    public RedBlackTree() {
        NIL = new Node(0, false, null, null, null);
        NIL.left = NIL;
        NIL.right = NIL;
        NIL.parent = NIL;
        root = NIL;
        size = 0;
    }

    public int size() {
        return size;
    }

    public boolean isEmpty() {
        return size == 0;
    }

    public void clear() {
        root = NIL;
        size = 0;
    }

    public boolean contains(int value) {
        return findNode(value) != NIL;
    }

    public boolean insert(int value) {
        Node parent = NIL;
        Node current = root;

        while (current != NIL) {
            parent = current;
            if (value < current.value) {
                current = current.left;
            } else if (value > current.value) {
                current = current.right;
            } else {
                return false;
            }
        }

        Node node = new Node(value, true, NIL, NIL, parent);
        if (parent == NIL) {
            root = node;
        } else if (value < parent.value) {
            parent.left = node;
        } else {
            parent.right = node;
        }

        size++;
        fixInsert(node);
        return true;
    }

    public boolean delete(int value) {
        Node z = findNode(value);
        if (z == NIL) {
            return false;
        }

        Node y = z;
        boolean yOriginalRed = y.red;
        Node x;

        if (z.left == NIL) {
            x = z.right;
            transplant(z, z.right);
        } else if (z.right == NIL) {
            x = z.left;
            transplant(z, z.left);
        } else {
            y = minimum(z.right);
            yOriginalRed = y.red;
            x = y.right;
            if (y.parent == z) {
                x.parent = y;
            } else {
                transplant(y, y.right);
                y.right = z.right;
                y.right.parent = y;
            }
            transplant(z, y);
            y.left = z.left;
            y.left.parent = y;
            y.red = z.red;
        }

        size--;
        if (!yOriginalRed) {
            fixDelete(x);
        }
        NIL.parent = NIL;
        NIL.red = false;
        return true;
    }

    public List<Integer> inOrder() {
        List<Integer> result = new ArrayList<>(size);
        traverseInOrder(root, result);
        return result;
    }

    public List<Integer> preOrder() {
        List<Integer> result = new ArrayList<>(size);
        traversePreOrder(root, result);
        return result;
    }

    public List<Integer> levelOrder() {
        List<Integer> result = new ArrayList<>(size);
        if (root == NIL) {
            return result;
        }
        Queue<Node> queue = new ArrayDeque<>();
        queue.add(root);
        while (!queue.isEmpty()) {
            Node current = queue.poll();
            result.add(current.value);
            if (current.left != NIL) {
                queue.add(current.left);
            }
            if (current.right != NIL) {
                queue.add(current.right);
            }
        }
        return result;
    }

    public void printTree() {
        if (root == NIL) {
            System.out.println("(empty tree)");
            return;
        }
        printNode(root, "", true, "ROOT");
    }

    private void printNode(Node node, String prefix, boolean isTail, String side) {
        String color = node.red ? "R" : "B";
        if (side.equals("ROOT")) {
            System.out.println(node.value + "(" + color + ")");
        } else {
            System.out.println(prefix + (isTail ? "\\-- " : "|-- ") + side + ": " + node.value + "(" + color + ")");
        }

        String childPrefix = side.equals("ROOT") ? "" : prefix + (isTail ? "    " : "|   ");
        boolean hasRight = node.right != NIL;
        boolean hasLeft = node.left != NIL;

        if (hasRight) {
            printNode(node.right, childPrefix, !hasLeft, "R");
        }
        if (hasLeft) {
            printNode(node.left, childPrefix, true, "L");
        }
    }

    private Node findNode(int value) {
        Node current = root;
        while (current != NIL) {
            if (value < current.value) {
                current = current.left;
            } else if (value > current.value) {
                current = current.right;
            } else {
                return current;
            }
        }
        return NIL;
    }

    private Node minimum(Node node) {
        while (node.left != NIL) {
            node = node.left;
        }
        return node;
    }

    private void transplant(Node u, Node v) {
        if (u.parent == NIL) {
            root = v;
        } else if (u == u.parent.left) {
            u.parent.left = v;
        } else {
            u.parent.right = v;
        }
        v.parent = u.parent;
    }

    private void leftRotate(Node x) {
        Node y = x.right;
        x.right = y.left;
        if (y.left != NIL) {
            y.left.parent = x;
        }
        y.parent = x.parent;
        if (x.parent == NIL) {
            root = y;
        } else if (x == x.parent.left) {
            x.parent.left = y;
        } else {
            x.parent.right = y;
        }
        y.left = x;
        x.parent = y;
    }

    private void rightRotate(Node y) {
        Node x = y.left;
        y.left = x.right;
        if (x.right != NIL) {
            x.right.parent = y;
        }
        x.parent = y.parent;
        if (y.parent == NIL) {
            root = x;
        } else if (y == y.parent.right) {
            y.parent.right = x;
        } else {
            y.parent.left = x;
        }
        x.right = y;
        y.parent = x;
    }

    private void fixInsert(Node z) {
        while (z.parent.red) {
            if (z.parent == z.parent.parent.left) {
                Node uncle = z.parent.parent.right;
                if (uncle.red) {
                    z.parent.red = false;
                    uncle.red = false;
                    z.parent.parent.red = true;
                    z = z.parent.parent;
                } else {
                    if (z == z.parent.right) {
                        z = z.parent;
                        leftRotate(z);
                    }
                    z.parent.red = false;
                    z.parent.parent.red = true;
                    rightRotate(z.parent.parent);
                }
            } else {
                Node uncle = z.parent.parent.left;
                if (uncle.red) {
                    z.parent.red = false;
                    uncle.red = false;
                    z.parent.parent.red = true;
                    z = z.parent.parent;
                } else {
                    if (z == z.parent.left) {
                        z = z.parent;
                        rightRotate(z);
                    }
                    z.parent.red = false;
                    z.parent.parent.red = true;
                    leftRotate(z.parent.parent);
                }
            }
        }
        root.red = false;
    }

    private void fixDelete(Node x) {
        while (x != root && !x.red) {
            if (x == x.parent.left) {
                Node w = x.parent.right;
                if (w.red) {
                    w.red = false;
                    x.parent.red = true;
                    leftRotate(x.parent);
                    w = x.parent.right;
                }
                if (!w.left.red && !w.right.red) {
                    w.red = true;
                    x = x.parent;
                } else {
                    if (!w.right.red) {
                        w.left.red = false;
                        w.red = true;
                        rightRotate(w);
                        w = x.parent.right;
                    }
                    w.red = x.parent.red;
                    x.parent.red = false;
                    w.right.red = false;
                    leftRotate(x.parent);
                    x = root;
                }
            } else {
                Node w = x.parent.left;
                if (w.red) {
                    w.red = false;
                    x.parent.red = true;
                    rightRotate(x.parent);
                    w = x.parent.left;
                }
                if (!w.right.red && !w.left.red) {
                    w.red = true;
                    x = x.parent;
                } else {
                    if (!w.left.red) {
                        w.right.red = false;
                        w.red = true;
                        leftRotate(w);
                        w = x.parent.left;
                    }
                    w.red = x.parent.red;
                    x.parent.red = false;
                    w.left.red = false;
                    rightRotate(x.parent);
                    x = root;
                }
            }
        }
        x.red = false;
    }

    private void traverseInOrder(Node node, List<Integer> out) {
        if (node == NIL) {
            return;
        }
        traverseInOrder(node.left, out);
        out.add(node.value);
        traverseInOrder(node.right, out);
    }

    private void traversePreOrder(Node node, List<Integer> out) {
        if (node == NIL) {
            return;
        }
        out.add(node.value);
        traversePreOrder(node.left, out);
        traversePreOrder(node.right, out);
    }
}