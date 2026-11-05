<%@ page contentType="text/html;charset=UTF-8" %>
<%
    request.setAttribute("pageTitle", "Audit trail");
    request.setAttribute("pageSubtitle", "Traceable records for actions, approvals, and Copilot activity.");
%>
<!doctype html>
<html lang="en">
    <head>
        <meta charset="UTF-8">
        <meta name="viewport" content="width=device-width, initial-scale=1.0">
        <title>Audit Trail</title>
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
                            <p class="eyebrow">IMMUTABLE EVENT LOG</p>
                            <h2>Today’s activity</h2>
                        </div>
                        <button class="secondary-button">Export record</button>
                    </div>
                    <table>
                        <thead>
                            <tr>
                                <th>Timestamp</th>
                                <th>Actor</th>
                                <th>Action</th>
                                <th>Reference</th>
                                <th>Outcome</th>
                            </tr>
                        </thead>
                        <tbody>
                            <tr>
                                <td>10:42:18</td>
                                <td>Operations User</td>
                                <td>Created service request draft</td>
                                <td>REQ-2026-0142</td>
                                <td>
                                    <span class="status pending">Awaiting approval</span>
                                </td>
                            </tr>
                            <tr>
                                <td>10:29:07</td>
                                <td>Operations User</td>
                                <td>Queried approved procedure</td>
                                <td>Card Replacement Procedure</td>
                                <td>
                                    <span class="status success">Grounded answer returned</span>
                                </td>
                            </tr>
                            <tr>
                                <td>09:16:33</td>
                                <td>System</td>
                                <td>Indexed document version</td>
                                <td>KB-2026-0081</td>
                                <td>
                                    <span class="status success">Completed</span>
                                </td>
                            </tr>
                            <tr>
                                <td>08:54:02</td>
                                <td>S. Adel</td>
                                <td>Submitted article update</td>
                                <td>REQ-2026-0137</td>
                                <td>
                                    <span class="status review">In review</span>
                                </td>
                            </tr>
                        </tbody>
                    </table>
                </section>
            </main>
        </div>
    </body>
</html>
