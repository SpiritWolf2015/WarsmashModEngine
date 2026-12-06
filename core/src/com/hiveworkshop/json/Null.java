package com.hiveworkshop.json;
import static com.hiveworkshop.json.JSONObject.*;

import java.io.Closeable;
import java.io.IOException;
import java.io.StringWriter;
import java.io.Writer;
import java.lang.annotation.Annotation;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.Collection;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Locale;
import java.util.Map;
import java.util.Map.Entry;
import java.util.ResourceBundle;
import java.util.Set;
import java.util.regex.Pattern;

    public  final class Null {

        /** NULL 对象本意只存在单个实例，因此 clone 方法返回自身。@return 返回 NULL。
         */
        @Override
        protected final Object clone() {
            return this;
        }

        /** Null 对象与 null 值及其自身相等。@param object 为待检测是否为 null 的对象，@return 参数对象是 JSONObject.NULL 或 null 时返回 true。
         */
        @Override
        public boolean equals(Object object) {
            return object == null || object == this;
        }
        /** Null 对象与 null 值及其自身相等。@return 始终返回 0。
         */
        @Override
        public int hashCode() {
            return 0;
        }

        /** 取 "null" 字符串值。@return 返回字符串 "null"。
         */
        @Override
        public String toString() {
            return "null";
        }
    }
