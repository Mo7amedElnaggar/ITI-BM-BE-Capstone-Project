<%@ page contentType="text/html;charset=UTF-8" %>
<%
    request.setAttribute("pageTitle", "Knowledge base");
    request.setAttribute("pageSubtitle", "Approved documents used to ground Copilot answers.");
%>
<!doctype html>
<html lang="en">
    <head>
        <meta charset="UTF-8">
        <meta name="viewport" content="width=device-width, initial-scale=1.0">
        <title>Knowledge Base</title>
        <link rel="stylesheet" href="/css/app.css">
    </head>
    <body>
        <div class="app-shell">
            <%@ include file="fragments/sidebar.jspf" %>
            <main class="main-content">
                <%@ include file="fragments/topbar.jspf" %>
                <section class="knowledge-toolbar">
                    <div class="search-box">⌕ <input placeholder="Search approved documents" aria-label="Search documents">
                    </div>
                    <button class="primary-button">+ Add document</button>
                </section>
                <section class="knowledge-grid">
                    <article class="document-card">
                        <div class="document-icon">PDF</div>
                        <p class="eyebrow">POLICY · VERSION 3.2</p>
                        <h2>Card Replacement Procedure</h2>
                        <p>Steps, controls, and exception handling for replacement card requests.</p>
                        <footer>
                            <span>Updated 12 Oct 2026</span>
                            <span class="status success">Indexed</span>
                        </footer>
                    </article>
                    <article class="document-card">
                        <div class="document-icon">PDF</div>
                        <p class="eyebrow">POLICY · VERSION 2.8</p>
                        <h2>Operations Approval Matrix</h2>
                        <p>Authorization levels and escalation rules for internal workflows.</p>
                        <footer>
                            <span>Updated 03 Sep 2026</span>
                            <span class="status success">Indexed</span>
                        </footer>
                    </article>
                    <article class="document-card">
                        <div class="document-icon">MD</div>
                        <p class="eyebrow">GUIDE · VERSION 1.4</p>
                        <h2>Service Request Handbook</h2>
                        <p>Standard templates and validation requirements for service requests.</p>
                        <footer>
                            <span>Updated 22 Aug 2026</span>
                            <span class="status success">Indexed</span>
                        </footer>
                    </article>
                    <article class="document-card upload-card">
                        <div class="upload-symbol">↑</div>
                        <h2>Add approved knowledge</h2>
                        <p>PDF and Markdown support. Documents will be reviewed and indexed before retrieval.</p>
                        <button class="secondary-button">Select file</button>
                    </article>
                </section>
            </main>
        </div>
    </body>
</html>
