function loadNavbar() {
    fetch('navbar.html')
        .then(response => response.text())
        .then(data => {
            document.getElementById('navbar-container').innerHTML = data;

            // Opcional: Mostrar o email do admin que deixámos fixo
            const userDisplay = document.getElementById('user-display');
            if (userDisplay) userDisplay.textContent = "admin@taskflow.pt";
        });
}

function logout() {
    // Por agora apenas redireciona, já que não temos o token ativo
    window.location.href = 'login.html';
}

// Executa quando a página abrir
document.addEventListener('DOMContentLoaded', loadNavbar);