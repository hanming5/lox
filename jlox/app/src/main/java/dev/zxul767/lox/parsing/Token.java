package dev.zxul767.lox.parsing;

public class Token {
  public final TokenType type;
  public final String lexeme;
  public final Object value;
  public final int line;
  // whether a newline (or a multi-line comment spanning several lines) appears
  // between this token and the one before it; needed for the "optional
  // semicolon" feature (see `clox/src/features_design.md`)
  public final boolean afterNewline;

  public Token(TokenType type, String lexeme) {
    this(type, lexeme, /*value:*/ null, /*line:*/ 1);
  }

  public Token(TokenType type, String lexeme, Object value, int line) {
    this(type, lexeme, value, line, /*afterNewline:*/ false);
  }

  public Token(TokenType type, String lexeme, Object value, int line, boolean afterNewline) {
    this.type = type;
    this.afterNewline = afterNewline;
    this.line = line;
    this.lexeme = lexeme;
    this.value = value; // some tokens (like numbers or string literals) have an associated value
  }

  public String toString() {
    return type + " " + lexeme + " " + value;
  }
}
