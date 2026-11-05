<%@ page contentType="text/html;charset=UTF-8" %>
<%
    request.setAttribute("pageTitle", "Ask Operations Copilot");
    request.setAttribute("pageSubtitle", "Get grounded answers from approved internal knowledge.");
%>
<!doctype html>
<html lang="en">
    <head>
        <meta charset="UTF-8">
        <meta name="viewport" content="width=device-width, initial-scale=1.0">
        <title>Ask Copilot</title>
        <link rel="stylesheet" href="/css/app.css">
    </head>
    <body>
        <div class="app-shell">
            <%@ include file="fragments/sidebar.jspf" %>
            <main class="main-content">
                <%@ include file="fragments/topbar.jspf" %>
                <section class="copilot-layout">
                    <article class="panel chat-panel">
                        <div class="chat-message assistant">
                            <div class="chat-avatar">AI</div>
                            <div>
                                <b>Operations Copilot</b>
                                <p>Hello. I can help with procedures, document-backed answers, and request preparation. What would you like to work on?</p>
                            </div>
                        </div>
                        <div class="chat-message user">
                            <div>
                                <b>You</b>
                                <p>What are the steps for a card replacement request?</p>
                            </div>
                        </div>
                        <div class="chat-message assistant">
                            <div class="chat-avatar">AI</div>
                            <div>
                                <b>Operations Copilot</b>
                                <p>Start with customer verification, confirm the card status, then prepare the replacement request. A supervisor approval is required before execution.</p>
                                <div class="citation">▤ Sources: Card Replacement Procedure §2.1 · Approval Matrix §4</div>
                            </div>
                        </div>
                        <form class="chat-composer" id="copilot-form">
                            <textarea id="copilot-input" placeholder="Ask a question about a procedure or workflow…" aria-label="Copilot question"></textarea>
                            <button type="submit">Send <span>↑</span>
                            </button>
                        </form>
                        <p class="disclaimer">Copilot answers are advisory. Follow the cited procedure and approval policy.</p>
                    </article>
                    <aside class="panel source-panel">
                        <p class="eyebrow">RETRIEVAL CONTEXT</p>
                        <h2>Approved sources</h2>
                        <div class="source-item">
                            <span>PDF</span>
                            <div>
                                <b>Card Replacement Procedure</b>
                                <small>Policy · v3.2 · updated 12 Oct 2026</small>
                            </div>
                        </div>
                        <div class="source-item">
                            <span>PDF</span>
                            <div>
                                <b>Operations Approval Matrix</b>
                                <small>Policy · v2.8 · updated 03 Sep 2026</small>
                            </div>
                        </div>
                        <hr>
                        <p class="eyebrow">SAFETY CHECK</p>
                        <div class="safe-box">✓ No external action can be executed from this workspace. Requests are always drafted first.</div>
                    </aside>
                </section>
            </main>
        </div>
        <script src="/js/app.js">
        </script>
    </body>
</html>
