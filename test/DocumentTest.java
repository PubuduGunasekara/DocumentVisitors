import document.Document;
import document.BasicStringVisitor;
import document.HtmlStringVisitor;
import document.MarkdownStringVisitor;
import document.WordCountVisitor;
import document.element.BasicText;
import document.element.BoldText;
import document.element.Heading;
import document.element.HyperText;
import document.element.ItalicText;
import document.element.Paragraph;

import org.junit.Test;
import static org.junit.Assert.*;

/**
 * JUnit 4 tests for all document elements, visitors, and Document methods.
 */
public class DocumentTest {

  // ══════════════════════════════════════════════════════════════════════════
  // Element construction & getters
  // ══════════════════════════════════════════════════════════════════════════

  @Test
  public void basicText_storesText() {
    BasicText bt = new BasicText("hello");
    assertEquals("hello", bt.getText());
  }

  @Test
  public void boldText_storesText() {
    BoldText bt = new BoldText("bold");
    assertEquals("bold", bt.getText());
  }

  @Test
  public void boldText_extendsBasicText() {
    assertTrue(new BoldText("x") instanceof BasicText);
  }

  @Test
  public void italicText_storesText() {
    ItalicText it = new ItalicText("slant");
    assertEquals("slant", it.getText());
  }

  @Test
  public void italicText_extendsBasicText() {
    assertTrue(new ItalicText("x") instanceof BasicText);
  }

  @Test
  public void hyperText_storesTextAndUrl() {
    HyperText ht = new HyperText("click me", "https://example.com");
    assertEquals("click me", ht.getText());
    assertEquals("https://example.com", ht.getUrl());
  }

  @Test
  public void hyperText_extendsBasicText() {
    assertTrue(new HyperText("a", "b") instanceof BasicText);
  }

  @Test
  public void heading_storesTextAndLevel() {
    Heading h = new Heading("Title", 2);
    assertEquals("Title", h.getText());
    assertEquals(2, h.getLevel());
  }

  @Test
  public void heading_extendsBasicText() {
    assertTrue(new Heading("x", 1) instanceof BasicText);
  }

  @Test
  public void paragraph_defaultConstructor_isEmpty() {
    Paragraph p = new Paragraph();
    assertTrue(p.getContent().isEmpty());
  }

  @Test
  public void paragraph_add_storesElement() {
    Paragraph p = new Paragraph();
    p.add(new BasicText("hello"));
    assertEquals(1, p.getContent().size());
  }

  @Test
  public void paragraph_getText_joinsWithSpace() {
    Paragraph p = new Paragraph();
    p.add(new BasicText("hello"));
    p.add(new BasicText("world"));
    assertEquals("hello world", p.getText());
  }

  @Test
  public void paragraph_getText_emptyIsEmpty() {
    Paragraph p = new Paragraph();
    assertEquals("", p.getText());
  }

  // ══════════════════════════════════════════════════════════════════════════
  // Document
  // ══════════════════════════════════════════════════════════════════════════

  @Test
  public void document_defaultConstructor_works() {
    Document doc = new Document();
    assertEquals(0, doc.countWords());
  }

  @Test
  public void document_add_allowsChaining() {
    Document doc = new Document();
    doc.add(new BasicText("hello"));
    doc.add(new BasicText("world"));
    assertEquals(2, doc.countWords());
  }

  // ══════════════════════════════════════════════════════════════════════════
  // WordCountVisitor
  // ══════════════════════════════════════════════════════════════════════════

  @Test
  public void wordCount_emptyDocument() {
    assertEquals(0, new Document().countWords());
  }

  @Test
  public void wordCount_singleWord() {
    Document doc = new Document();
    doc.add(new BasicText("hello"));
    assertEquals(1, doc.countWords());
  }

  @Test
  public void wordCount_multipleWords() {
    Document doc = new Document();
    doc.add(new BasicText("one two three"));
    assertEquals(3, doc.countWords());
  }

  @Test
  public void wordCount_boldText() {
    Document doc = new Document();
    doc.add(new BoldText("strong word"));
    assertEquals(2, doc.countWords());
  }

  @Test
  public void wordCount_italicText() {
    Document doc = new Document();
    doc.add(new ItalicText("lean"));
    assertEquals(1, doc.countWords());
  }

  @Test
  public void wordCount_hyperText_countsDisplayTextOnly() {
    Document doc = new Document();
    doc.add(new HyperText("click here", "https://example.com"));
    assertEquals(2, doc.countWords());
  }

  @Test
  public void wordCount_heading() {
    Document doc = new Document();
    doc.add(new Heading("My Title", 1));
    assertEquals(2, doc.countWords());
  }

  @Test
  public void wordCount_paragraph() {
    Document doc = new Document();
    Paragraph p = new Paragraph();
    p.add(new BasicText("hello"));
    p.add(new BoldText("world"));
    doc.add(p);
    assertEquals(2, doc.countWords());
  }

  @Test
  public void wordCount_blankTextNotCounted() {
    Document doc = new Document();
    doc.add(new BasicText("   "));
    assertEquals(0, doc.countWords());
  }

  @Test
  public void wordCount_emptyString() {
    Document doc = new Document();
    doc.add(new BasicText(""));
    assertEquals(0, doc.countWords());
  }

  @Test
  public void wordCount_mixedDocument() {
    Document doc = new Document();
    doc.add(new Heading("Chapter One", 1));   // 2
    Paragraph p = new Paragraph();
    p.add(new BasicText("The quick"));        // 2
    p.add(new ItalicText("brown fox"));       // 2
    p.add(new HyperText("jumps", "u://x"));   // 1
    doc.add(p);
    doc.add(new BoldText("Done"));            // 1
    assertEquals(8, doc.countWords());
  }

  @Test
  public void wordCount_directVisitor_getCount() {
    WordCountVisitor v = new WordCountVisitor();
    new BasicText("one two").accept(v);
    assertEquals(2, v.getCount());
  }

  // ══════════════════════════════════════════════════════════════════════════
  // BasicStringVisitor
  // ══════════════════════════════════════════════════════════════════════════

  @Test
  public void basic_singleBasicText() {
    Document doc = new Document();
    doc.add(new BasicText("hello"));
    assertEquals("hello", doc.toText(new BasicStringVisitor()));
  }

  @Test
  public void basic_multipleElements_spaceSeparated() {
    Document doc = new Document();
    doc.add(new BasicText("A"));
    doc.add(new BasicText("B"));
    doc.add(new BasicText("C"));
    assertEquals("A B C", doc.toText(new BasicStringVisitor()));
  }

  @Test
  public void basic_boldIgnoresFormatting() {
    Document doc = new Document();
    doc.add(new BoldText("bold"));
    assertEquals("bold", doc.toText(new BasicStringVisitor()));
  }

  @Test
  public void basic_italicIgnoresFormatting() {
    Document doc = new Document();
    doc.add(new ItalicText("lean"));
    assertEquals("lean", doc.toText(new BasicStringVisitor()));
  }

  @Test
  public void basic_hypertextShowsTextOnly() {
    Document doc = new Document();
    doc.add(new HyperText("click here", "https://x.com"));
    assertEquals("click here", doc.toText(new BasicStringVisitor()));
  }

  @Test
  public void basic_headingIgnoresLevel() {
    Document doc = new Document();
    doc.add(new Heading("My Title", 3));
    assertEquals("My Title", doc.toText(new BasicStringVisitor()));
  }

  @Test
  public void basic_paragraphJoinsChildrenWithSpace() {
    Document doc = new Document();
    Paragraph p = new Paragraph();
    p.add(new BasicText("hello"));
    p.add(new BoldText("world"));
    doc.add(p);
    assertEquals("hello world", doc.toText(new BasicStringVisitor()));
  }

  @Test
  public void basic_emptyDocument() {
    assertEquals("", new Document().toText(new BasicStringVisitor()));
  }

  @Test
  public void basic_toString_matchesReturnValue() {
    BasicStringVisitor v = new BasicStringVisitor();
    Document doc = new Document();
    doc.add(new BasicText("hi"));
    String returned = doc.toText(v);
    assertEquals(returned, v.toString());
  }

  @Test
  public void basic_fullDocument() {
    Document doc = new Document();
    doc.add(new Heading("Title", 1));
    Paragraph p = new Paragraph();
    p.add(new BasicText("Some"));
    p.add(new ItalicText("text"));
    p.add(new HyperText("here", "http://a.com"));
    doc.add(p);
    assertEquals("Title Some text here", doc.toText(new BasicStringVisitor()));
  }

  // ══════════════════════════════════════════════════════════════════════════
  // HtmlStringVisitor
  // ══════════════════════════════════════════════════════════════════════════

  @Test
  public void html_basicText() {
    Document doc = new Document();
    doc.add(new BasicText("plain"));
    assertEquals("plain", doc.toText(new HtmlStringVisitor()));
  }

  @Test
  public void html_boldText() {
    Document doc = new Document();
    doc.add(new BoldText("strong"));
    assertEquals("<b>strong</b>", doc.toText(new HtmlStringVisitor()));
  }

  @Test
  public void html_italicText() {
    Document doc = new Document();
    doc.add(new ItalicText("lean"));
    assertEquals("<i>lean</i>", doc.toText(new HtmlStringVisitor()));
  }

  @Test
  public void html_hyperText() {
    Document doc = new Document();
    doc.add(new HyperText("click", "https://x.com"));
    assertEquals("<a href=\"https://x.com\">click</a>", doc.toText(new HtmlStringVisitor()));
  }

  @Test
  public void html_heading_level1() {
    Document doc = new Document();
    doc.add(new Heading("Title", 1));
    assertEquals("<h1>Title</h1>", doc.toText(new HtmlStringVisitor()));
  }

  @Test
  public void html_heading_level3() {
    Document doc = new Document();
    doc.add(new Heading("Sub", 3));
    assertEquals("<h3>Sub</h3>", doc.toText(new HtmlStringVisitor()));
  }

  @Test
  public void html_paragraph_wrapsInPTag() {
    Document doc = new Document();
    Paragraph p = new Paragraph();
    p.add(new BasicText("hello"));
    p.add(new BoldText("world"));
    doc.add(p);
    assertEquals("<p>hello <b>world</b></p>", doc.toText(new HtmlStringVisitor()));
  }

  @Test
  public void html_paragraph_withItalicAndHyperText() {
    Document doc = new Document();
    Paragraph p = new Paragraph();
    p.add(new ItalicText("go"));
    p.add(new HyperText("here", "http://a.com"));
    doc.add(p);
    assertEquals("<p><i>go</i> <a href=\"http://a.com\">here</a></p>",
        doc.toText(new HtmlStringVisitor()));
  }

  @Test
  public void html_multipleElements_newlineSeparated() {
    Document doc = new Document();
    doc.add(new Heading("H", 1));
    doc.add(new BasicText("text"));
    assertEquals("<h1>H</h1>\ntext", doc.toText(new HtmlStringVisitor()));
  }

  @Test
  public void html_emptyDocument() {
    assertEquals("", new Document().toText(new HtmlStringVisitor()));
  }

  @Test
  public void html_toString_matchesReturnValue() {
    HtmlStringVisitor v = new HtmlStringVisitor();
    Document doc = new Document();
    doc.add(new BasicText("hi"));
    String returned = doc.toText(v);
    assertEquals(returned, v.toString());
  }

  @Test
  public void html_fullDocument() {
    Document doc = new Document();
    doc.add(new Heading("Guide", 1));
    Paragraph p = new Paragraph();
    p.add(new BasicText("Visit"));
    p.add(new HyperText("here", "http://a.com"));
    p.add(new ItalicText("now"));
    doc.add(p);
    doc.add(new BoldText("Done"));
    String expected = "<h1>Guide</h1>\n"
        + "<p>Visit <a href=\"http://a.com\">here</a> <i>now</i></p>\n"
        + "<b>Done</b>";
    assertEquals(expected, doc.toText(new HtmlStringVisitor()));
  }

  // ══════════════════════════════════════════════════════════════════════════
  // MarkdownStringVisitor
  // ══════════════════════════════════════════════════════════════════════════

  @Test
  public void md_basicText() {
    Document doc = new Document();
    doc.add(new BasicText("plain"));
    assertEquals("plain", doc.toText(new MarkdownStringVisitor()));
  }

  @Test
  public void md_boldText() {
    Document doc = new Document();
    doc.add(new BoldText("strong"));
    assertEquals("**strong**", doc.toText(new MarkdownStringVisitor()));
  }

  @Test
  public void md_italicText() {
    Document doc = new Document();
    doc.add(new ItalicText("lean"));
    assertEquals("*lean*", doc.toText(new MarkdownStringVisitor()));
  }

  @Test
  public void md_hyperText() {
    Document doc = new Document();
    doc.add(new HyperText("click", "https://x.com"));
    assertEquals("[click](https://x.com)", doc.toText(new MarkdownStringVisitor()));
  }

  @Test
  public void md_heading_level1() {
    Document doc = new Document();
    doc.add(new Heading("Title", 1));
    assertEquals("# Title", doc.toText(new MarkdownStringVisitor()));
  }

  @Test
  public void md_heading_level3() {
    Document doc = new Document();
    doc.add(new Heading("Sub", 3));
    assertEquals("### Sub", doc.toText(new MarkdownStringVisitor()));
  }

  @Test
  public void md_heading_level6() {
    Document doc = new Document();
    doc.add(new Heading("Deep", 6));
    assertEquals("###### Deep", doc.toText(new MarkdownStringVisitor()));
  }

  @Test
  public void md_paragraph_joinsChildren() {
    Document doc = new Document();
    Paragraph p = new Paragraph();
    p.add(new BasicText("hello"));
    p.add(new BoldText("world"));
    doc.add(p);
    assertEquals("hello **world**", doc.toText(new MarkdownStringVisitor()));
  }

  @Test
  public void md_paragraph_withItalicAndHyperText() {
    Document doc = new Document();
    Paragraph p = new Paragraph();
    p.add(new ItalicText("go"));
    p.add(new HyperText("here", "http://a.com"));
    doc.add(p);
    assertEquals("*go* [here](http://a.com)", doc.toText(new MarkdownStringVisitor()));
  }

  @Test
  public void md_multipleElements_newlineSeparated() {
    Document doc = new Document();
    doc.add(new Heading("H", 2));
    doc.add(new BasicText("body"));
    assertEquals("## H\nbody", doc.toText(new MarkdownStringVisitor()));
  }

  @Test
  public void md_emptyDocument() {
    assertEquals("", new Document().toText(new MarkdownStringVisitor()));
  }

  @Test
  public void md_toString_matchesReturnValue() {
    MarkdownStringVisitor v = new MarkdownStringVisitor();
    Document doc = new Document();
    doc.add(new BasicText("hi"));
    String returned = doc.toText(v);
    assertEquals(returned, v.toString());
  }

  @Test
  public void md_fullDocument() {
    Document doc = new Document();
    doc.add(new Heading("Guide", 1));
    Paragraph p = new Paragraph();
    p.add(new BasicText("Visit"));
    p.add(new HyperText("here", "http://a.com"));
    p.add(new ItalicText("now"));
    doc.add(p);
    doc.add(new BoldText("Done"));
    String expected = "# Guide\n"
        + "Visit [here](http://a.com) *now*\n"
        + "**Done**";
    assertEquals(expected, doc.toText(new MarkdownStringVisitor()));
  }

  // ══════════════════════════════════════════════════════════════════════════
  // accept() dispatch — verifies double-dispatch works correctly
  // ══════════════════════════════════════════════════════════════════════════

  @Test
  public void accept_basicText_callsVisitBasicText() {
    BasicStringVisitor v = new BasicStringVisitor();
    new BasicText("hi").accept(v);
    assertEquals("hi", v.toString());
  }

  @Test
  public void accept_boldText_callsVisitBoldText() {
    HtmlStringVisitor v = new HtmlStringVisitor();
    new BoldText("hi").accept(v);
    assertEquals("<b>hi</b>", v.toString());
  }

  @Test
  public void accept_italicText_callsVisitItalicText() {
    HtmlStringVisitor v = new HtmlStringVisitor();
    new ItalicText("hi").accept(v);
    assertEquals("<i>hi</i>", v.toString());
  }

  @Test
  public void accept_hyperText_callsVisitHyperText() {
    HtmlStringVisitor v = new HtmlStringVisitor();
    new HyperText("hi", "http://x.com").accept(v);
    assertEquals("<a href=\"http://x.com\">hi</a>", v.toString());
  }

  @Test
  public void accept_heading_callsVisitHeading() {
    HtmlStringVisitor v = new HtmlStringVisitor();
    new Heading("hi", 2).accept(v);
    assertEquals("<h2>hi</h2>", v.toString());
  }

  @Test
  public void accept_paragraph_callsVisitParagraph() {
    HtmlStringVisitor v = new HtmlStringVisitor();
    Paragraph p = new Paragraph();
    p.add(new BasicText("hi"));
    p.accept(v);
    assertEquals("<p>hi</p>", v.toString());
  }
}
