package com.ruoyi.common.utils.html;

import java.util.regex.Pattern;

/**
 * 轻量 HTML 清洗工具（用于 CMS 富文本，防止脚本注入）
 * <p>
 * 仅保留常规排版标签，移除 script/style/iframe 等危险标签、事件属性与 javascript: 协议。
 * </p>
 */
public class HtmlSanitizer
{
    private static final Pattern DANGEROUS_BLOCK = Pattern.compile(
            "(?is)<(script|style|iframe|object|embed|form)[^>]*>.*?</\\1\\s*>");
    private static final Pattern DANGEROUS_TAG = Pattern.compile(
            "(?i)</?(script|style|iframe|object|embed|form)[^>]*>");
    private static final Pattern EVENT_ATTR = Pattern.compile(
            "(?i)\\son[a-z]+\\s*=\\s*(\"[^\"]*\"|'[^']*'|[^\\s>]+)");
    private static final Pattern JS_PROTOCOL = Pattern.compile(
            "(?i)(href|src)\\s*=\\s*(\"|')\\s*javascript:[^\"']*\\2");

    private HtmlSanitizer()
    {
    }

    /**
     * 清洗 HTML 内容
     */
    public static String clean(String html)
    {
        if (html == null || html.isEmpty())
        {
            return html;
        }
        String result = DANGEROUS_BLOCK.matcher(html).replaceAll("");
        result = DANGEROUS_TAG.matcher(result).replaceAll("");
        result = EVENT_ATTR.matcher(result).replaceAll("");
        result = JS_PROTOCOL.matcher(result).replaceAll("$1=\"#\"");
        return result;
    }

    /**
     * 去除全部标签，仅保留纯文本（用于摘要）
     */
    public static String cleanText(String html)
    {
        if (html == null || html.isEmpty())
        {
            return html;
        }
        return html.replaceAll("(?is)<[^>]+>", "").trim();
    }
}
