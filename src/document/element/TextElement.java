package document.element;

import document.DocumentVisitor;

/**
 * Interface that represents an element in our document.
 */
public interface TextElement {

  /**
   * Returns the text contained within the element.
   *
   * @return the text
   */
  public String getText();

  /**
   * Accepts a visitor and calls the appropriate visit method.
   *
   * @param <R>     the return type of the visitor
   * @param visitor the visitor
   * @return the result of the visit
   */
  public <R> R accept(DocumentVisitor<R> visitor);
}
