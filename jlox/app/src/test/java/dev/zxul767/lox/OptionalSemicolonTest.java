package dev.zxul767.lox.parsing;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.*;

import java.util.List;
import java.util.stream.Collectors;
import org.junit.jupiter.api.Test;

// see "optional semicolon" in `clox/src/features_design.md`
class OptionalSemicolonTest {
  private static List<Stmt> parse(String source) {
    Scanner scanner = new Scanner(source);
    return new Parser(scanner.scanTokens()).parse();
  }

  @Test
  void scannerMarksTokensThatFollowANewline() {
    List<Token> tokens = new Scanner("a\nb /* c */ c /*\n*/ d // e\nf").scanTokens();
    List<Boolean> afterNewline =
        tokens.stream().map(token -> token.afterNewline).collect(Collectors.toList());

    // a, b, c, d, f, EOF
    assertThat(afterNewline, is(List.of(false, true, false, true, true, false)));
  }

  @Test
  void newlineActsAsStatementDelimiter() {
    List<Stmt> statements = parse("var a = 1\nvar b = a + 1\nprintln(b)\n");

    assertEquals(3, statements.size());
    assertThat(statements.get(0), instanceOf(Stmt.Var.class));
    assertThat(statements.get(1), instanceOf(Stmt.Var.class));
    assertThat(statements.get(2), instanceOf(Stmt.Expression.class));
  }

  @Test
  void multilineCommentSpanningLinesActsAsStatementDelimiter() {
    List<Stmt> statements = parse("var a = \"a\"/*\ncomment\n*/var b = \"b\"");

    assertEquals(2, statements.size());
  }

  @Test
  void statementsOnTheSameLineStillNeedASemicolon() {
    List<Stmt> statements = parse("var a = 1 /* comment */ var b = 2");

    assertThat(statements.size(), lessThan(2));
  }

  @Test
  void expressionsCanContinueOnTheNextLine() {
    List<Stmt> statements = parse("12\n    + 12");

    assertEquals(1, statements.size());
    Expr expression = ((Stmt.Expression) statements.get(0)).expression;
    assertEquals("(+ 12.0 12.0)", new AstPrinter().print(expression));
  }

  @Test
  void lastStatementInBlockDoesNotNeedASemicolon() {
    List<Stmt> statements = parse("fun f(x) { return x + 1 } class A { m() { return 2 } }");

    assertEquals(2, statements.size());
    Stmt.Return returned = (Stmt.Return) ((Stmt.Function) statements.get(0)).body.get(0);
    assertNotNull(returned.value);
  }

  @Test
  void bareReturnFollowedByNewlineReturnsNothing() {
    List<Stmt> statements = parse("fun f() {\n  return\n}");

    assertEquals(1, statements.size());
    Stmt.Return returned = (Stmt.Return) ((Stmt.Function) statements.get(0)).body.get(0);
    assertNull(returned.value);
  }

  @Test
  void explicitSemicolonsStillWork() {
    List<Stmt> statements =
        parse("var a = 1; var b = 2; a + b; for (var i = 0; i < 3; i = i + 1) a;");

    assertEquals(4, statements.size());
  }
}
