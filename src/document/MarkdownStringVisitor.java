package document;

import document.element.BasicText;
import document.element.BoldText;
import document.element.Heading;
import document.element.HyperText;
import document.element.ItalicText;
import document.element.Paragraph;

/**
 * Generates a Markdown representation of a document.
 *
 * Formatting:
 *   BasicText  → plain text
 *   BoldText   → {@code **text**}
 *   ItalicText → {@code *text*}
 *   HyperText  → {@code [text](url)}
 *   Paragraph  → children joined by space (no wrapper)
 *   Heading    → {@code # text} through {@code ###### text} by level
 *
 * Top-level elements are separated by "\n".
 */
public class MarkdownStringVisitor implements DocumentVisitor<String> {

  private final StringBuilder result = new StringBuilder();

  @Override
  public String visitBasicText(BasicText current) {
    return append(current.getText());
  }

  @Override
  public String visitBoldText(BoldText current) {
    return append("**" + current.getText() + "**");
  }

  @Override
  public String visitItalicText(ItalicText current) {
    return append("*" + current.getText() + "*");
  }

  @Override
  public String visitHyperText(HyperText current) {
    return append("[" + current.getText() + "](" + current.getUrl() + ")");
  }

  @Override
  public String visitHeading(Heading current) {
    return append("#".repeat(current.getLevel()) + " " + current.getText());
  }

  @Override
  public String visitParagraph(Paragraph current) {
    StringBuilder inner = new StringBuilder();
    for (BasicText child : current.getContent()) {
      if (inner.length() > 0) {
        inner.append(" ");
      }
      inner.append(inlineMarkdown(child));
    }
    return append(inner.toString());
  }

  /**
   * Returns the inline Markdown fragment for a child element.
   */
  private String inlineMarkdown(BasicText child) {
    if (child instanceof BoldText) {
      return "**" + child.getText() + "**";
    } else if (child instanceof ItalicText) {
      return "*" + child.getText() + "*";
    } else if (child instanceof HyperText) {
      HyperText ht = (HyperText) child;
      return "[" + ht.getText() + "](" + ht.getUrl() + ")";
    } else {
      return child.getText();
    }
  }

  private String append(String fragment) {
    if (result.length() > 0) {
      result.append("\n");
    }
    result.append(fragment);
    return result.toString();
  }

  @Override
  public String toString() {
    return result.toString();
  }
}
