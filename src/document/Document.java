package document;

import java.util.ArrayList;
import java.util.List;

import document.element.TextElement;

public class Document {

  private List<TextElement> content;

  public Document() {
    content = new ArrayList<>();
  }

  public void add(TextElement e) {
    content.add(e);
  }

  /**
   * Counts the total number of words in this document.
   *
   * @return the word count
   */
  public int countWords() {
    WordCountVisitor visitor = new WordCountVisitor();
    for (TextElement element : content) {
      element.accept(visitor);
    }
    return visitor.getCount();
  }

  /**
   * Converts this document to a string using the provided visitor.
   * The visitor accumulates its result; call toString() on the visitor
   * to retrieve the formatted string.
   *
   * @param visitor the string visitor to use
   * @return the string representation produced by the visitor
   */
  public String toText(DocumentVisitor<String> visitor) {
    for (TextElement element : content) {
      element.accept(visitor);
    }
    return visitor.toString();
  }
}
