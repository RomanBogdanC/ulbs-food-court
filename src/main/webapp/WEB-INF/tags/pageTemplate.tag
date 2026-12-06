<%@ tag description="Base page template" pageEncoding="UTF-8" %>
<%@ attribute name="pageTitle" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>${not empty pageTitle ? pageTitle : 'ULBS Food Court'}</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css"
          rel="stylesheet"
          integrity="sha384-QWTKZyjpPEjISv5WaRU9OFeRpok6YctnYmDr5pNlyT2bRjXh0JMhjY6hW+ALEwIH"
          crossorigin="anonymous">
    <style>
        @media print {
            .no-print {
                display: none !important;
            }
            main.container {
                margin-top: 0 !important;
                padding-top: 0 !important;
                max-width: 100% !important;
            }
        }
    </style>
</head>
<body>
<jsp:include page="/WEB-INF/pages/menu.jsp" />

<main class="container mt-5 pt-4">
    <jsp:doBody/>
</main>

<jsp:include page="/WEB-INF/pages/footer.jsp" />

<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"
        integrity="sha384-YvpcrYf0tY3lHB60NNkmXc5s9fDVZLESaAA55NDzOxhy9GkcIdslK1eN7N6jIeHz"
        crossorigin="anonymous"></script>
<script src="${pageContext.request.contextPath}/scripts/form-validation.js"></script>
</body>
</html>
