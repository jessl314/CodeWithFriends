package com.codewithfriends.dto;

/**
 * full code text spanning html, css, javascript
 */
public class WorkspaceSnapshot {
    private String html;
    private String css;
    private String javascript;
    private int htmlRevision;
    private int cssRevision;
    private int javascriptRevision;

    public WorkspaceSnapshot() {}

    public WorkspaceSnapshot(String html, String css, String javascript, int htmlRevision, int cssRevision, int javascriptRevision) {
        this.html = html;
        this.css = css;
        this.javascript = javascript;
        this.htmlRevision = htmlRevision;
        this.cssRevision = cssRevision;
        this.javascriptRevision = javascriptRevision;
    }

    public String getHtml() { return html; }
    public void setHtml(String html) { this.html = html; }
    public String getCss() { return css; }
    public void setCss(String css) { this.css = css; }
    public String getJavascript() { return javascript; }
    public void setJavascript(String javascript) { this.javascript = javascript; }
    public int getHtmlRevision() { return htmlRevision; }
    public void setHtmlRevision(int htmlRevision) { this.htmlRevision = htmlRevision; }
    public int getCssRevision() { return cssRevision; }
    public void setCssRevision(int cssRevision) { this.cssRevision = cssRevision; }
    public int getJavascriptRevision() { return javascriptRevision; }
    public void setJavascriptRevision(int javascriptRevision) { this.javascriptRevision = javascriptRevision; }
   

}