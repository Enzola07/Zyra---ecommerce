document.addEventListener('DOMContentLoaded', function() {
    // Validação de imagens
    const inputImagens = document.getElementById('product-images');
    if (inputImagens) {
        const erroImagens = document.createElement('div');
        erroImagens.id = 'image-error';
        erroImagens.style.color = 'red';
        erroImagens.style.marginTop = '8px';
        erroImagens.style.display = 'none';
        inputImagens.parentNode.appendChild(erroImagens);

        inputImagens.addEventListener('change', function(event) {
            const maxSize = 1 * 1024 * 1024;
            const files = event.target.files;
            let algumInvalido = false, nomeArquivo = '';
            for (let i = 0; i < files.length; i++) {
                if (files[i].size > maxSize) {
                    algumInvalido = true;
                    nomeArquivo = files[i].name;
                    break;
                }
            }
            if (algumInvalido) {
                erroImagens.textContent = `O arquivo "${nomeArquivo}" excede o tamanho máximo de 1MB.`;
                erroImagens.style.display = 'block';
                event.target.value = null;
            } else {
                erroImagens.textContent = '';
                erroImagens.style.display = 'none';
            }
        });
    }

    // Máscara para campos de preço
    function formatarPreco(input) {
        let valor = input.value.replace(/\D/g, "");
        valor = (valor / 100).toFixed(2) + "";
        valor = valor.replace(".", ",");
        valor = valor.replace(/(\d)(?=(\d{3})+(?!\d))/g, "$1.");
        input.value = valor;
    }
    ['cost-price', 'sale-price'].forEach(id => {
        const el = document.getElementById(id);
        if (el) el.addEventListener('input', function() { formatarPreco(this); });
    });

    // Máscara para campo Peso
    const peso = document.getElementById('product-weight');
    if (peso) {
        peso.addEventListener('input', function() {
            let valor = this.value.replace(/\D/g, "");
            valor = (valor / 1000).toFixed(3) + "";
            valor = valor.replace(".", ",");
            this.value = valor;
        });
    }

    // Máscara para campo de Quantidade em Estoque
    const estoque = document.getElementById('stock-quantity');
    if (estoque) {
        estoque.addEventListener('keydown', function(e) {
            if (
                (e.key >= '0' && e.key <= '9') ||
                ['Backspace', 'Delete', 'Home', 'End'].includes(e.key)
            ) return;
            e.preventDefault();
        });
    }

    // Exibe subcategoria após selecionar gênero
    const generoRadios = document.querySelectorAll('input[name="genero"]');
    const subcatSection = document.querySelector('.subcategory-section');
    if (subcatSection) subcatSection.style.display = 'none';
    generoRadios.forEach(radio => {
        radio.addEventListener('change', function() {
            if (document.querySelector('input[name="genero"]:checked')) {
                subcatSection.style.display = 'block';
            }
        });
    });

    // Exibe sub-subcategoria conforme seleção
    const subcatAcessorios = document.getElementById('subcat-acessorios');
    const subcats = {
        'acessoriosRoupas': document.getElementById('subcat-acessoriosRoupas'),
        'acessoriosVariados': document.getElementById('subcat-acessoriosVariados'),
        'acessoriosEsportivos': document.getElementById('subcat-acessoriosEsportivos')
    };
    Object.values(subcats).forEach(el => { if (el) el.style.display = 'none'; });
    if (subcatAcessorios) {
        subcatAcessorios.addEventListener('change', function() {
            Object.entries(subcats).forEach(([key, el]) => {
                if (el) el.style.display = (this.value === key) ? 'block' : 'none';
            });
        });
    }
});