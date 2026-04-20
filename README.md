# Rich-Text Document Visitor

A Java implementation of the **Visitor design pattern** applied to a rich-text document model. The project demonstrates how to add new operations (word counting, plain-text rendering, HTML rendering, Markdown rendering) to a fixed set of document element classes without modifying those classes.

## Project Structure

```
src/
  document/
    Document.java               # Generic document; holds a list of TextElements
    DocumentVisitor.java        # Generic visitor interface (parameterized by return type)
    WordCountVisitor.java        # Counts words across all text elements
    BasicStringVisitor.java      # Renders document as plain text
    HtmlStringVisitor.java       # Renders document as HTML
    MarkdownStringVisitor.java   # Renders document as Markdown
    element/
      TextElement.java           # Interface for all document elements
      BasicText.java             # Plain text
      BoldText.java              # Bold text  (<b>, **)
      ItalicText.java            # Italic text (<i>, *)
      HyperText.java             # Hyperlink  (<a href>, [text](url))
      Heading.java               # Heading with level 1–6
      Paragraph.java             # Container for inline text elements
test/
  DocumentTest.java              # JUnit 4 test suite (~60 tests, near-100% coverage)
```

## Design

### Visitor Pattern
`DocumentVisitor<R>` is a generic interface with one `visit` method per element type. The type parameter `R` lets the same pattern serve different return types:

| Visitor | `R` | What it does |
|---|---|---|
| `WordCountVisitor` | `Integer` | Accumulates a word count via `getCount()` |
| `BasicStringVisitor` | `String` | Joins all element text with spaces |
| `HtmlStringVisitor` | `String` | Wraps elements in HTML tags, joined by `\n` |
| `MarkdownStringVisitor` | `String` | Wraps elements in Markdown syntax, joined by `\n` |

Each element class implements `accept(DocumentVisitor<R> visitor)`, which calls the correct `visit` method on the visitor — this is the **double-dispatch** that makes the pattern work.

### String Visitors
The three string visitors are stateful accumulators. Each call to `visitX()` appends a formatted fragment to an internal `StringBuilder`. Calling `toString()` on the visitor (or using the return value of `Document.toText()`) returns the full accumulated result.

### Paragraph Children
`Paragraph` stores children as `List<BasicText>`. Since `BoldText`, `ItalicText`, and `HyperText` all extend `BasicText`, inline formatting inside a paragraph is handled by checking the runtime type of each child element and applying the appropriate formatting tags.

## Usage

```java
Document doc = new Document();
doc.add(new Heading("Getting Started", 1));

Paragraph p = new Paragraph();
p.add(new BasicText("Visit"));
p.add(new HyperText("our site", "https://example.com"));
p.add(new ItalicText("today"));
doc.add(p);

doc.add(new BoldText("Welcome!"));

// Word count
int words = doc.countWords(); // 6

// Plain text
String plain = doc.toText(new BasicStringVisitor());
// → "Getting Started Visit our site today Welcome!"

// HTML
String html = doc.toText(new HtmlStringVisitor());
// → "<h1>Getting Started</h1>\n<p>Visit <a href="https://example.com">our site</a> <i>today</i></p>\n<b>Welcome!</b>"

// Markdown
String md = doc.toText(new MarkdownStringVisitor());
// → "# Getting Started\nVisit [our site](https://example.com) *today*\n**Welcome!**"
```

## Running the Tests

The test suite uses **JUnit 4**. With JUnit 4 on your classpath:

```bash
# Compile
javac -cp junit-4.xx.jar -d out $(find src -name "*.java") test/DocumentTest.java

# Run
java -cp out:junit-4.xx.jar:hamcrest-core.jar org.junit.runner.JUnitCore DocumentTest
```

## Element Formatting Reference

| Element | HTML | Markdown |
|---|---|---|
| `BasicText` | plain text | plain text |
| `BoldText` | `<b>text</b>` | `**text**` |
| `ItalicText` | `<i>text</i>` | `*text*` |
| `HyperText` | `<a href="url">text</a>` | `[text](url)` |
| `Heading` (level n) | `<hn>text</hn>` | `###...# text` (n hashes) |
| `Paragraph` | `<p>children</p>` | children joined by space |
