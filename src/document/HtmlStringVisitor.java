package document;

import document.element.BasicText;
import document.element.BoldText;
import document.element.Heading;
import document.element.HyperText;
import document.element.ItalicText;
import document.element.Paragraph;

/**
 * Generates an HTML representation of a document.
 *
 * Formatting:
 *   BasicText  → plain text
 *   BoldText   → {@code <b>text</b>}
 *   ItalicText → {@code <i>text</i>}
 *   HyperText  → {@code <a href="url">text</a>}
 *   Paragraph  → {@code <p>children</p>} (children joined by space)
 *   Heading    → {@code <h1>text</h1>} … {@code <h6>text</h6>}
 *
 * Top-level elements are separated by "\n".
 */
public class HtmlStringVisitor implements DocumentVisitor<String> {

  private final StringBuilder result = new StringBuilder();

  @Override
  public String visitBasicText(BasicText current) {
    return append(current.getText());
  }

  @Override
  public String visitBoldText(BoldText current) {
    return append("<b>" + current.getText() + "</b>");
  }

  @Override
  public String visitItalicText(ItalicText current) {
    return append("<i>" + current.getText() + "</i>");
  }

  @Override
  public String visitHyperText(HyperText current) {
    return append("<a href=\"" + current.getUrl() + "\">" + current.getText() + "</a>");
  }

  @Override
  public String visitHeading(Heading current) {
    int lvl = current.getLevel();
    return append("<h" + lvl + ">" + current.getText() + "</h" + lvl + ">");
  }

  @Override
  public String visitParagraph(Paragraph current) {
    StringBuilder inner = new StringBuilder();
    for (BasicText child : current.getContent()) {
      if (inner.length() > 0) {
        inner.append(" ");
      }
      // Use the child's own HTML representation inline
      inner.append(inlineHtml(child));
    }
    return append("<p>" + inner + "</p>");
  }

  /**
   * Returns the inline HTML fragment for a child element without appending to result.
   */
  private String inlineHtml(BasicText child) {
    if (child instanceof BoldText) {
      return "<b>" + child.getText() + "</b>";
    } else if (child instanceof ItalicText) {
      return "<i>" + child.getText() + "</i>";
    } else if (child instanceof HyperText) {
      HyperText ht = (HyperText) child;
      return "<a href=\"" + ht.getUrl() + "\">" + ht.getText() + "</a>";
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
