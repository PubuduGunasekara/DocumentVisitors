package document;

import document.element.BasicText;
import document.element.BoldText;
import document.element.Heading;
import document.element.HyperText;
import document.element.ItalicText;
import document.element.Paragraph;

/**
 * Generates a plain-text representation of a document.
 * Each element contributes only its text content; formatting is ignored.
 * Elements are separated by a single space.
 */
public class BasicStringVisitor implements DocumentVisitor<String> {

  private final StringBuilder result = new StringBuilder();

  @Override
  public String visitBasicText(BasicText current) {
    return append(current.getText());
  }

  @Override
  public String visitBoldText(BoldText current) {
    return append(current.getText());
  }

  @Override
  public String visitItalicText(ItalicText current) {
    return append(current.getText());
  }

  @Override
  public String visitHyperText(HyperText current) {
    return append(current.getText());
  }

  @Override
  public String visitHeading(Heading current) {
    return append(current.getText());
  }

  @Override
  public String visitParagraph(Paragraph current) {
    StringBuilder paraBuilder = new StringBuilder();
    for (BasicText child : current.getContent()) {
      if (paraBuilder.length() > 0) {
        paraBuilder.append(" ");
      }
      paraBuilder.append(child.getText());
    }
    return append(paraBuilder.toString());
  }

  /** Appends a fragment (with a leading space if not the first) and returns the full result. */
  private String append(String fragment) {
    if (result.length() > 0) {
      result.append(" ");
    }
    result.append(fragment);
    return result.toString();
  }

  @Override
  public String toString() {
    return result.toString();
  }
}
