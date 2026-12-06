package com.hiveworkshop.json;

/** JSON.org 的类在出问题时抛出 JSONException。@author JSON.org，@version 2015-12-09
 */
public class JSONException extends RuntimeException {
    /** 序列化标识 */
    private static final long serialVersionUID = 0;

    /** 构造带说明消息的 JSONException。@param message 为异常原因的详情。
     */
    public JSONException(final String message) {
        super(message);
    }

    /** 构造带说明消息与原因的 JSONException。@param message 为异常原因的详情，@param cause 为原因。
     */
    public JSONException(final String message, final Throwable cause) {
        super(message, cause);
    }

    /** 由指定原因构造新的 JSONException。@param cause 为原因。
     */
    public JSONException(final Throwable cause) {
        super(cause.getMessage(), cause);
    }

}
