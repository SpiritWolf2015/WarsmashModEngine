package com.hiveworkshop.json;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.io.StringReader;

/*
Copyright (c) 2002 JSON.org

Permission is hereby granted, free of charge, to any person obtaining a copy
of this software and associated documentation files (the "Software"), to deal
in the Software without restriction, including without limitation the rights
to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
copies of the Software, and to permit persons to whom the Software is
furnished to do so, subject to the following conditions:

The above copyright notice and this permission notice shall be included in all
copies or substantial portions of the Software.

The Software shall be used for Good, not Evil.

THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE
SOFTWARE.
 */

/** JSONTokener 接收源字符串并从中提取字符与 token，JSONObject 与 JSONArray 的构造器用它解析 JSON 源字符串。@author JSON.org，@version 2014-05-03
 */
public class JSONTokener {
    /** 当前行上的当前读取字符位置。 */
    private long character;
    /** 标志，表示是否已发现输入结束。 */
    private boolean eof;
    /** 输入的当前读取索引。 */
    private long index;
    /** 输入的当前行。 */
    private long line;
    /** 上一次从输入读取的字符。 */
    private char previous;
    /** 输入的 Reader。 */
    private final Reader reader;
    /** 标志，表示曾请求过上一个字符。 */
    private boolean usePrevious;
    /** 上一行读取的字符数。 */
    private long characterPreviousLine;


    /** 由 Reader 构造 JSONTokener，调用方须关闭该 Reader。@param reader 为 reader。
     */
    public JSONTokener(Reader reader) {
        this.reader = reader.markSupported()
                ? reader
                        : new BufferedReader(reader);
        this.eof = false;
        this.usePrevious = false;
        this.previous = 0;
        this.index = 0;
        this.character = 1;
        this.characterPreviousLine = 0;
        this.line = 1;
    }


    /** 由 InputStream 构造 JSONTokener，调用方须关闭该输入流。@param inputStream 为来源。
     */
    public JSONTokener(InputStream inputStream) {
        this(new InputStreamReader(inputStream));
    }


    /** 由字符串构造 JSONTokener。@param s 为源字符串。
     */
    public JSONTokener(String s) {
        this(new StringReader(s));
    }


    /** 回退一个字符。这提供某种前瞻能力，可在尝试解析下一个数字或标识符前检测是否为数字或字母。@throws JSONException 表示试图回退超过一步或已位于字符串开头。
     */
    public void back() throws JSONException {
        if (this.usePrevious || this.index <= 0) {
            throw new JSONException("Stepping back two steps is not supported");
        }
        this.decrementIndexes();
        this.usePrevious = true;
        this.eof = false;
    }

    /**
     * Decrements the indexes for the {@link #back()} method based on the previous character read.
     */
    private void decrementIndexes() {
        this.index--;
        if(this.previous=='\r' || this.previous == '\n') {
            this.line--;
            this.character=this.characterPreviousLine ;
        } else if(this.character > 0){
            this.character--;
        }
    }

    /**
     * Get the hex value of a character (base16).
     * @param c A character between '0' and '9' or between 'A' and 'F' or
     * between 'a' and 'f'.
     * @return  An int between 0 and 15, or -1 if c was not a hex digit.
     */
    public static int dehexchar(char c) {
        if (c >= '0' && c <= '9') {
            return c - '0';
        }
        if (c >= 'A' && c <= 'F') {
            return c - ('A' - 10);
        }
        if (c >= 'a' && c <= 'f') {
            return c - ('a' - 10);
        }
        return -1;
    }

    /** 检查是否已到达输入末尾。@return 位于文件末尾且未回退时返回 true。
     */
    public boolean end() {
        return this.eof && !this.usePrevious;
    }


    /**
     * Determine if the source string still contains characters that next()
     * can consume.
     * @return true if not yet at the end of the source.
     * @throws JSONException thrown if there is an error stepping forward
     *  or backward while checking for more data.
     */
    public boolean more() throws JSONException {
        if(this.usePrevious) {
            return true;
        }
        try {
            this.reader.mark(1);
        } catch (IOException e) {
            throw new JSONException("Unable to preserve stream position", e);
        }
        try {
            // -1 is EOF, but next() can not consume the null character '\0'
            if(this.reader.read() <= 0) {
                this.eof = true;
                return false;
            }
            this.reader.reset();
        } catch (IOException e) {
            throw new JSONException("Unable to read the next character from the stream", e);
        }
        return true;
    }


    /** 取源字符串中的下一个字符。@return 返回下一个字符，超出源字符串末尾时返回 0，@throws JSONException 表示读取源字符串出错。
     */
    public char next() throws JSONException {
        int c;
        if (this.usePrevious) {
            this.usePrevious = false;
            c = this.previous;
        } else {
            try {
                c = this.reader.read();
            } catch (IOException exception) {
                throw new JSONException(exception);
            }
        }
        if (c <= 0) { // 流结束
            this.eof = true;
            return 0;
        }
        this.incrementIndexes(c);
        this.previous = (char) c;
        return this.previous;
    }

    /** 根据上一次读取的字符与作为当前字符传入的字符递增内部索引。@param c 为当前读取的字符。
     */
    private void incrementIndexes(int c) {
        if(c > 0) {
            this.index++;
            if(c=='\r') {
                this.line++;
                this.characterPreviousLine = this.character;
                this.character=0;
            }else if (c=='\n') {
                if(this.previous != '\r') {
                    this.line++;
                    this.characterPreviousLine = this.character;
                }
                this.character=0;
            } else {
                this.character++;
            }
        }
    }

    /** 消耗下一个字符并检查它是否与指定字符匹配。@param c 为待匹配字符，@return 返回该字符，@throws JSONException 表示字符不匹配。
     */
    public char next(char c) throws JSONException {
        char n = this.next();
        if (n != c) {
            if(n > 0) {
                throw this.syntaxError("Expected '" + c + "' and instead saw '" +
                        n + "'");
            }
            throw this.syntaxError("Expected '" + c + "' and instead saw ''");
        }
        return n;
    }


    /** 取接下来 n 个字符。@param n 为要取的字符数，@return 返回含 n 个字符的字符串，@throws JSONException 表示源字符串剩余不足 n 个字符时的子串越界错误。
     */
    public String next(int n) throws JSONException {
        if (n == 0) {
            return "";
        }

        char[] chars = new char[n];
        int pos = 0;

        while (pos < n) {
            chars[pos] = this.next();
            if (this.end()) {
                throw this.syntaxError("Substring bounds error");
            }
            pos += 1;
        }
        return new String(chars);
    }


    /** 取字符串中的下一个字符并跳过空白。@throws JSONException 表示读取源字符串出错，@return 返回一个字符，无更多字符时返回 0。
     */
    public char nextClean() throws JSONException {
        for (;;) {
            char c = this.next();
            if (c == 0 || c > ' ') {
                return c;
            }
        }
    }


    /**
     * Return the characters up to the next close quote character.
     * Backslash processing is done. The formal JSON format does not
     * allow strings in single quotes, but an implementation is allowed to
     * accept them.
     * @param quote The quoting character, either
     *      <code>"</code>&nbsp;<small>(double quote)</small> or
     *      <code>'</code>&nbsp;<small>(single quote)</small>.
     * @return      A String.
     * @throws JSONException Unterminated string.
     */
    public String nextString(char quote) throws JSONException {
        char c;
        StringBuilder sb = new StringBuilder();
        for (;;) {
            c = this.next();
                        {
            	final Object _sw181 = c;
            		if ((((Character) _sw181) == 0) || (((Character) _sw181) == '\n') || (((Character) _sw181) == '\r')) {

            			                throw this.syntaxError("Unterminated string");

            		}
            		else if ((((Character) _sw181) == '\\')) {

            			                c = this.next();
            			                                {
            			                	final Object _sw139 = c;
            			                		if ((((Character) _sw139) == 'b')) {

            			                			                    sb.append('\b');


            			                		}
            			                		else if ((((Character) _sw139) == 't')) {

            			                			                    sb.append('\t');


            			                		}
            			                		else if ((((Character) _sw139) == 'n')) {

            			                			                    sb.append('\n');


            			                		}
            			                		else if ((((Character) _sw139) == 'f')) {

            			                			                    sb.append('\f');


            			                		}
            			                		else if ((((Character) _sw139) == 'r')) {

            			                			                    sb.append('\r');


            			                		}
            			                		else if ((((Character) _sw139) == 'u')) {

            			                			                    try {
            			                			                        sb.append((char)Integer.parseInt(this.next(4), 16));
            			                			                    } catch (NumberFormatException e) {
            			                			                        throw this.syntaxError("Illegal escape.", e);
            			                			                    }


            			                		}
            			                		else if ((((Character) _sw139) == '"') || (((Character) _sw139) == '\'') || (((Character) _sw139) == '\\') || (((Character) _sw139) == '/')) {

            			                			                    sb.append(c);


            			                		}
            			                		else {

            			                			                    throw this.syntaxError("Illegal escape.");

            			                		}
            			                }


            		}
            		else {

            			                if (c == quote) {
            			                    return sb.toString();
            			                }
            			                sb.append(c);

            		}
            }
        }
    }


    /** 取直到指定字符或行尾（以先到者为准）之前的文本，不含该字符。@param delimiter 为分隔符字符，@return 返回字符串，@throws JSONException 表示查找分隔符时出错。
     */
    public String nextTo(char delimiter) throws JSONException {
        StringBuilder sb = new StringBuilder();
        for (;;) {
            char c = this.next();
            if (c == delimiter || c == 0 || c == '\n' || c == '\r') {
                if (c != 0) {
                    this.back();
                }
                return sb.toString().trim();
            }
            sb.append(c);
        }
    }


    /** 取直到任一指定分隔符字符或行尾（以先到者为准）之前的文本，不含分隔符。@param delimiters 为分隔符字符集合，@return 返回去掉首尾空白的字符串，@throws JSONException 表示查找分隔符时出错。
     */
    public String nextTo(String delimiters) throws JSONException {
        char c;
        StringBuilder sb = new StringBuilder();
        for (;;) {
            c = this.next();
            if (delimiters.indexOf(c) >= 0 || c == 0 ||
                    c == '\n' || c == '\r') {
                if (c != 0) {
                    this.back();
                }
                return sb.toString().trim();
            }
            sb.append(c);
        }
    }


    /** 取下一个值，可以是 Boolean、Double、Integer、JSONArray、JSONObject、Long、String 或 JSONObject.NULL。@throws JSONException 表示语法错误，@return 返回一个对象。
     */
    public Object nextValue() throws JSONException {
        char c = this.nextClean();
        String string;

                {
        	final Object _sw138 = c;
        		if ((((Character) _sw138) == '"') || (((Character) _sw138) == '\'')) {

        			            return this.nextString(c);

        		}
        		else if ((((Character) _sw138) == '{')) {

        			            this.back();
        			            return new JSONObject(this);

        		}
        		else if ((((Character) _sw138) == '[')) {

        			            this.back();
        			            return new JSONArray(this);

        		}
        }

        /*
         * Handle unquoted text. This could be the values true, false, or
         * null, or it can be a number. An implementation (such as this one)
         * is allowed to also accept non-standard forms.
         *
         * Accumulate characters until we reach the end of the text or a
         * formatting character.
         */

        StringBuilder sb = new StringBuilder();
        while (c >= ' ' && ",:]}/\\\"[{;=#".indexOf(c) < 0) {
            sb.append(c);
            c = this.next();
        }
        if (!this.eof) {
            this.back();
        }

        string = sb.toString().trim();
        if ("".equals(string)) {
            throw this.syntaxError("Missing value");
        }
        return JSONObject.stringToValue(string);
    }


    /** 跳过字符直到下一个字符为所求字符；若未找到所求字符，则不跳过任何字符。@param to 为要跳到的字符，@return 返回所求字符，未找到时返回 0，@throws JSONException 表示查找该字符时出错。
     */
    public char skipTo(char to) throws JSONException {
        char c;
        try {
            long startIndex = this.index;
            long startCharacter = this.character;
            long startLine = this.line;
            this.reader.mark(1000000);
            do {
                c = this.next();
                if (c == 0) {
                    // in some readers, reset() may throw an exception if
                    // 输入剩余部分大于
                    // the mark size (1,000,000 above).
                    this.reader.reset();
                    this.index = startIndex;
                    this.character = startCharacter;
                    this.line = startLine;
                    return 0;
                }
            } while (c != to);
            this.reader.mark(1);
        } catch (IOException exception) {
            throw new JSONException(exception);
        }
        this.back();
        return c;
    }

    /** 构造用于表示语法错误的 JSONException。@param message 为错误消息，@return 返回适合抛出的 JSONException 对象。
     */
    public JSONException syntaxError(String message) {
        return new JSONException(message + this.toString());
    }

    /** 构造用于表示语法错误的 JSONException。@param message 为错误消息，@param causedBy 为引发错误的 throwable，@return 返回适合抛出的 JSONException 对象。
     */
    public JSONException syntaxError(String message, Throwable causedBy) {
        return new JSONException(message + this.toString(), causedBy);
    }

    /**
     * Make a printable string of this JSONTokener.
     *
     * @return " at {index} [character {character} line {line}]"
     */
    @Override
    public String toString() {
        return " at " + this.index + " [character " + this.character + " line " +
                this.line + "]";
    }
}
