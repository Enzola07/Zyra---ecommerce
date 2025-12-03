document.addEventListener('DOMContentLoaded', () => {
    const contentArea = document.getElementById('conteudo');


    if (userLoggedIn) {
        contentArea.innerHTML = '<li>' +
            '   <a href="#">icon</a>' +
            '   <ul class="submenu">' +
            '       <li><a th:href="@{/login}">Log-out</a></li>' +
            '       <li><a th:href="@{historicoCompras}">Historico Compras</a></li>' +
            '   </ul> ' +
            '</li>';
    } else {
        contentArea.innerHTML = '<li class="d-none d-lg-block"><a th:href="@{login}" class="btn header-btn" style="background-color: #44006DFF; color: white; border-radius: 50px; width: 150px;">Conecte-se</a></li>';
    }
});