<%@ page contentType="text/html;charset=UTF-8" %>
<%
    request.setAttribute("pageTitle", "Approval queue");
    request.setAttribute("pageSubtitle", "Review requests requiring an authorized decision.");
%>
<!doctype html>
<html lang="en">
    <head>
        <meta charset="UTF-8">
        <meta name="viewport" content="width=device-width, initial-scale=1.0">
        <title>Approvals</title>
        <link rel="stylesheet" href="/css/app.css">
    </head>
    <body>
        <div class="app-shell">
            <%@ include file="fragments/sidebar.jspf" %>
            <main class="main-content">
                <%@ include file="fragments/topbar.jspf" %>
                <section class="panel table-panel">
                    <div class="panel-heading">
                        <div>
                            <p class="eyebrow">WORKFLOW CONTROL</p>
                            <h2>Pending decisions</h2>
                        </div>
                        <button class="secondary-button">Filter ▾</button>
                    </div>
                    <table>
                        <thead>
                            <tr>
                                <th>Request</th>
                                <th>Submitted by</th>
                                <th>Submitted</th>
                                <th>Risk check</th>
                                <th>Status</th>
                                <th>
                                </th>
                            </tr>
                        </thead>
                        <tbody>
                            <tr>
                                <td>
                                    <b>Card replacement request</b>
                                    <small>REQ-2026-0142 · Retail Operations</small>
                                </td>
                                <td>N. Ahmed</td>
                                <td>Today, 10:42</td>
                                <td>
                                    <span class="risk medium">Medium</span>
                                </td>
                                <td>
                                    <span class="status pending">Pending approval</span>
                                </td>
                                <td>
                                    <button class="row-button">Review</button>
                                </td>
                            </tr>
                            <tr>
                                <td>
                                    <b>Transfer limit amendment</b>
                                    <small>REQ-2026-0139 · Treasury</small>
                                </td>
                                <td>M. Hassan</td>
                                <td>Today, 09:18</td>
                                <td>
                                    <span class="risk high">High</span>
                                </td>
                                <td>
                                    <span class="status pending">Pending approval</span>
                                </td>
                                <td>
                                    <button class="row-button">Review</button>
                                </td>
                            </tr>
                            <tr>
                                <td>
                                    <b>Knowledge article update</b>
                                    <small>REQ-2026-0137 · Compliance</small>
                                </td>
                                <td>S. Adel</td>
                                <td>Yesterday, 16:04</td>
                                <td>
                                    <span class="risk low">Low</span>
                                </td>
                                <td>
                                    <span class="status review">Content review</span>
                                </td>
                                <td>
                                    <button class="row-button">Review</button>
                                </td>
                            </tr>
                        </tbody>
                    </table>
                </section>
                <section class="workflow-note">
                    <b>Workflow protection</b>
                    <span>Every request remains a draft until a supervisor approves it. Execution will be simulated and fully audited.</span>
                </section>
            </main>
        </div>
    </body>
</html>
