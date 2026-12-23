grammar AsterSchema;

// Aster 类型定义 DSL 语法（ANTLR 4）
//
// 统一模型：程序由语句组成，语句是赋值或调用；调用可带命名参数、version 子句与尾随块。
// 空白字符（含换行）全部忽略，语句之间以分号分隔，最后一条语句与块末尾的分号可省略。
// infix 调用（expr IDENT expr）只允许出现在定界符内（参数、列表、括号），
// 语句层表达式不含 infix，避免相邻语句在没有分号时被拼成一条 infix 表达式。
// 函数名、参数与块作用域属于语义层，不在语法层校验。

// ─────────────────────────── 语法规则 ───────────────────────────

program
    : statement ( SEMI statement )* SEMI? EOF
    ;

statement
    : assignment
    | call
    ;

assignment
    : IDENT ASSIGN statementValue
    ;

// 调用形式：
//   fn(a, b = c)              普通调用
//   fn(a) { ... }             尾随块（块绑定为调用的最后一个参数）
//   fn(a) version 2 { ... }   声明式调用，带定义版本
//   computed { ... }          无括号、仅带块的调用
call
    : IDENT LPAREN arguments? RPAREN versionClause? block?     # callWithArgs
    | IDENT block                                               # callBlockOnly
    ;

versionClause
    : VERSION INT
    ;

arguments
    : argument ( COMMA argument )* COMMA?
    ;

argument
    : IDENT ASSIGN expression                                   # namedArgument
    | expression                                                # positionalArgument
    ;

block
    : LBRACE ( statement ( SEMI statement )* SEMI? )? RBRACE
    ;

// 完整表达式：允许 infix 调用，在参数、列表与括号这类定界上下文中使用
expression
    : BANG expression                                           # not
    | MINUS expression                                          # negate
    | expression ( STAR | SLASH ) expression                    # multiplicative
    | expression ( PLUS | MINUS ) expression                    # additive
    | expression IDENT expression                               # infixCall
    | expression ( EQ | NEQ | LT | LE | GT | GE ) expression    # comparison
    | expression AND expression                                 # conjunction
    | expression OR expression                                  # disjunction
    | primary                                                   # atom
    ;

// 语句层表达式：与 expression 相同，但不含 infix 调用
statementValue
    : BANG statementValue                                       # sNot
    | MINUS statementValue                                      # sNegate
    | statementValue ( STAR | SLASH ) statementValue            # sMultiplicative
    | statementValue ( PLUS | MINUS ) statementValue            # sAdditive
    | statementValue ( EQ | NEQ | LT | LE | GT | GE ) statementValue   # sComparison
    | statementValue AND statementValue                         # sConjunction
    | statementValue OR statementValue                          # sDisjunction
    | primary                                                   # sAtom
    ;

primary
    : call                                                      # callValue
    | identifier                                                # identifierValue
    | literal                                                   # literalValue
    | LPAREN expression RPAREN                                  # parenthesized
    | listLiteral                                               # listValue
    ;

listLiteral
    : LBRACK ( expression ( COMMA expression )* COMMA? )? RBRACK
    ;

identifier
    : IDENT ( DOT IDENT )*
    | VERSION
    ;

literal
    : STRING
    | INT
    | DECIMAL
    | TRUE
    | FALSE
    | NULL
    ;

// ─────────────────────────── 词法规则 ───────────────────────────

SEMI   : ';' ;
COMMA  : ',' ;
LPAREN : '(' ;
RPAREN : ')' ;
LBRACE : '{' ;
RBRACE : '}' ;
LBRACK : '[' ;
RBRACK : ']' ;
ASSIGN : '=' ;
EQ     : '==' ;
NEQ    : '!=' ;
LE     : '<=' ;
GE     : '>=' ;
LT     : '<' ;
GT     : '>' ;
AND    : '&&' ;
OR     : '||' ;
BANG   : '!' ;
STAR   : '*' ;
SLASH  : '/' ;
PLUS   : '+' ;
MINUS  : '-' ;
DOT    : '.' ;

VERSION : 'version' ;
TRUE    : 'true' ;
FALSE   : 'false' ;
NULL    : 'null' ;

INT     : DIGIT+ ;
DECIMAL : DIGIT+ '.' DIGIT+ ;
STRING  : '"' ( ESC | ~["\\\r\n] )* '"' ;
IDENT   : [A-Za-z_] [A-Za-z0-9_]* ;

LINE_COMMENT  : '//' ~[\r\n]* -> skip ;
BLOCK_COMMENT : '/*' .*? '*/' -> skip ;
WS            : [ \t\r\n]+ -> skip ;

fragment ESC   : '\\' [btnfr"\\] | '\\u' HEX HEX HEX HEX ;
fragment HEX   : [0-9a-fA-F] ;
fragment DIGIT : [0-9] ;
