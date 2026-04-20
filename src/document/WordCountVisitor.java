package document;

import document.element.BasicText;
import document.element.BoldText;
import document.element.Heading;
import document.element.HyperText;
import document.element.ItalicText;
import document.element.Paragraph;

/**
 * A visitor that counts the total number of words across all text elements.
 */
public class WordCountVisitor implements DocumentVisitor<Integer> {

  private int count = 0;

  /**
   * Returns the accumulated word count.
   *
   * @return total words counted so far
   */
  public int getCount() {
    return count;
  }

  @Override
  public Integer visitBasicText(BasicText current) {
    return addWords(current.getText());
  }

  @Override
  public Integer visitBoldText(BoldText current) {
    return addWords(current.getText());
  }

  @Override
  public Integer visitItalicText(ItalicText current) {
    return addWords(current.getText());
  }

  @Override
  public Integer visitHyperText(HyperText current) {
    // Count only the display text, not the URL
    return addWords(current.getText());
  }

  @Override
  public Integer visitHeading(Heading current) {
    return addWords(current.getText());
  }

  @Override
  public Integer visitParagraph(Paragraph current) {
    int paragraphCount = 0;
    for (BasicText child : current.getContent()) {
      paragraphCount += child.accept(this);
    }
    return paragraphCount;
  }

  private int addWords(String text) {
    if (text == null || text.isBlank()) {
      return 0;
    }
    String[] words = text.trim().split("\\s+");
    int added = 0;
    for (String word : words) {
      if (!word.isEmpty()) {
        added++;
      }
    }
    count += added;
    return added;
  }
}
