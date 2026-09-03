package tree;

import java.util.ArrayList;
import java.util.List;

/**
 * Node structure for generating visual parse tree representations.
 */
public class ParseTreeNode {
    private final String label;
    private final String value;
    private final List<ParseTreeNode> children;

    public ParseTreeNode(String label, String value) {
        this.label = label;
        this.value = value;
        this.children = new ArrayList<>();
    }

    public ParseTreeNode(String label) {
        this(label, null);
    }

    public void addChild(ParseTreeNode child) {
        if (child != null) {
            this.children.add(child);
        }
    }

    public String getLabel() {
        return label;
    }

    public String getValue() {
        return value;
    }

    public List<ParseTreeNode> getChildren() {
        return children;
    }

    public int getDepth() {
        if (children.isEmpty()) {
            return 1;
        }
        int maxChildDepth = 0;
        for (ParseTreeNode child : children) {
            maxChildDepth = Math.max(maxChildDepth, child.getDepth());
        }
        return 1 + maxChildDepth;
    }

    public String toTreeString() {
        StringBuilder sb = new StringBuilder();
        buildTreeString(sb, "", true);
        return sb.toString();
    }

    private void buildTreeString(StringBuilder sb, String prefix, boolean isTail) {
        sb.append(prefix);
        sb.append(isTail ? "└── " : "├── ");
        sb.append(label);
        if (value != null && !value.isEmpty()) {
            sb.append("(").append(value).append(")");
        }
        sb.append("\n");

        for (int i = 0; i < children.size(); i++) {
            boolean tail = (i == children.size() - 1);
            children.get(i).buildTreeString(sb, prefix + (isTail ? "    " : "│   "), tail);
        }
    }

    @Override
    public String toString() {
        return label + (value != null ? "(" + value + ")" : "");
    }
}
