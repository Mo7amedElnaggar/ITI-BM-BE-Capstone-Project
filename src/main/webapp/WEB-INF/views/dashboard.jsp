<%@ page contentType="text/html;charset=UTF-8" %>
<%
    request.setAttribute("pageTitle", "Operations overview");
    request.setAttribute("pageSubtitle", "A clear view of your work, approvals, and knowledge activity.");
%>
<!doctype html>
<html lang="en">
    <head>
        <meta charset="UTF-8">
        <meta name="viewport" content="width=device-width, initial-scale=1.0">
        <title>Operations Overview</title>
        <link rel="stylesheet" href="/css/app.css">
    </head>
    <body>
        <div class="app-shell">
            <%@ include file="fragments/sidebar.jspf" %>
            <main class="main-content">
                <%@ include file="fragments/topbar.jspf" %>
                
                <section class="metric-grid">
                    <article class="metric-card">
                        <p>Pending approvals</p>
                        <strong>3</strong>
                        <span class="warning-text">Requires supervisor action</span>
                    </article>
                    <article class="metric-card">
                        <p>Open requests</p>
                        <strong>12</strong>
                        <span>4 updated today</span>
                    </article>
                    <article class="metric-card">
                        <p>Knowledge coverage</p>
                        <strong>94%</strong>
                        <span class="success-text">Documents indexed</span>
                    </article>
                    <article class="metric-card">
                        <p>Copilot sessions</p>
                        <strong>28</strong>
                        <span>Across your unit this week</span>
                    </article>
                </section>
                
                <section class="content-grid">
                    <article class="panel copilot-preview">
                        <div class="panel-heading">
                            <div>
                                <p class="eyebrow">AI ASSISTANT</p>
                                <h2>What can I help with?</h2>
                            </div>
                            <a href="/copilot">Open workspace →</a>
                        </div>
                        <p class="muted">Ask about bank procedures, draft a service request, or validate a workflow. Answers are grounded in approved internal documents.</p>
                        <div class="suggestion-grid">
                            <a href="/copilot">Summarize the card replacement process</a>
                            <a href="/copilot">Create a draft service request</a>
                            <a href="/copilot">Check approval requirements</a>
                        </div>
                    </article>
                    
                    <article class="panel">
                        <div class="panel-heading">
                            <div>
                                <p class="eyebrow">ATTENTION NEEDED</p>
                                <h2>Approval queue</h2>
                            </div>
                            <a href="/approvals">View all →</a>
                        </div>
                        <div class="request-row">
                            <div class="request-icon">CR</div>
                            <div>
                                <b>Card replacement request</b>
                                <small>REQ-2026-0142 · Retail Operations</small>
                            </div>
                            <span class="status pending">Pending</span>
                        </div>
                        <div class="request-row">
                            <div class="request-icon">TR</div>
                            <div>
                                <b>Transfer limit amendment</b>
                                <small>REQ-2026-0139 · Treasury</small>
                            </div>
                            <span class="status pending">Pending</span>
                        </div>
                        <div class="request-row">
                            <div class="request-icon">KB</div>
                            <div>
                                <b>Knowledge article update</b>
                                <small>REQ-2026-0137 · Compliance</small>
                            </div>
                            <span class="status review">Review</span>
                        </div>
                    </article>
                </section>
                
                <section class="panel activity">
                    <div class="panel-heading">
                        <div>
                            <p class="eyebrow">LATEST ACTIVITY</p>
                            <h2>Recent workflow events</h2>
                        </div>
                        <a href="/audit">Full audit trail →</a>
                    </div>
                    <table>
                        <thead>
                            <tr>
                                <th>Event</th>
                                <th>Actor</th>
                                <th>Time</th>
                                <th>Status</th>
                            </tr>
                        </thead>
                        <tbody>
                            <tr>
                                <td>Request submitted · REQ-2026-0142</td>
                                <td>Operations User</td>
                                <td>10:42 AM</td>
                                <td>
                                    <span class="status pending">Awaiting approval</span>
                                </td>
                            </tr>
                            <tr>
                                <td>Procedure searched · Card Replacement</td>
                                <td>Operations User</td>
                                <td>10:29 AM</td>
                                <td>
                                    <span class="status success">Completed</span>
                                </td>
                            </tr>
                            <tr>
                                <td>Knowledge document indexed</td>
                                <td>System</td>
                                <td>09:16 AM</td>
                                <td>
                                    <span class="status success">Completed</span>
                                </td>
                            </tr>
                        </tbody>
                    </table>
                </section>
            </main>
        </div>
    </body>
</html>
