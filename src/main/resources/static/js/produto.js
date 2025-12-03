/* produto.js - integrado
   - filtros por data-category / data-sub
   - carousel, gallery, freight, toasts, quick buttons, view controls
   - mantém compatibilidade com seu HTML atual
*/

document.addEventListener('DOMContentLoaded', () => {
    // inicializações principais
    initCarousel();
    initAllFilters();    // filtros (novo)
    initSearchIfExists();
    initViewControls();
    initQuickButtons();
    initBuyButtons();
    initSizeSelection();
    injectAdditionalStyles();
    initGalleryIfExists();
    initVariants();
    initFreight();
    wireActions();
});

// ---------------------------
// FILTROS - versão integrada
// ---------------------------
function initAllFilters() {
    const categoryFilter = document.getElementById('category-filter');       // subCategoria
    const sportFilter = document.getElementById('sub-filter');               // futebol, basquete...
    const variedFilter = document.getElementById('varied-sub-filter');       // mochilas, garrafas
    const clothesFilter = document.getElementById('clothes-sub-filter');     // bones, luvas, meias

    const products = document.querySelectorAll('.product-card');
    if (!products.length) return;

    function applyFilters() {
        const subCategoria = categoryFilter.value; // exatamente: acessoriosEsportivos | acessoriosVariados | acessoriosRoupas

        const esporte = sportFilter.value;
        const variado = variedFilter.value;
        const roupa = clothesFilter.value;

        products.forEach(product => {
            let show = true;

            const prodSubCategoria = product.dataset.category; // vem do banco
            const prodSubSub = product.dataset.sub;             // vem do banco

            // ✅ 1. FILTRO POR SUB_CATEGORIA
            if (subCategoria && prodSubCategoria !== subCategoria) {
                show = false;
            }

            // ✅ 2. FILTRO POR SUB_SUB_CATEGORIA CONFORME A SUB_CATEGORIA
            if (subCategoria === 'acessoriosEsportivos' && esporte) {
                if (prodSubSub !== esporte) show = false;
            }

            if (subCategoria === 'acessoriosVariados' && variado) {
                if (prodSubSub !== variado) show = false;
            }

            if (subCategoria === 'acessoriosRoupas' && roupa) {
                if (prodSubSub !== roupa) show = false;
            }

            product.style.display = show ? 'block' : 'none';
        });

        updateProductCount();
    }

    function updateProductCount() {
        const visible = document.querySelectorAll('.product-card:not([style*="display: none"])').length;
        const title = document.querySelector('.section-title');
        if (title) title.textContent = `Nossos Produtos (${visible})`;
    }

    // ✅ AO TROCAR A SUB_CATEGORIA, LIMPA OS OUTROS FILTROS
    categoryFilter.addEventListener('change', () => {
        sportFilter.value = '';
        variedFilter.value = '';
        clothesFilter.value = '';
        applyFilters();
    });

    sportFilter.addEventListener('change', applyFilters);
    variedFilter.addEventListener('change', applyFilters);
    clothesFilter.addEventListener('change', applyFilters);

    applyFilters();
}
// ---------------------------
// CAROUSEL
// ---------------------------
function initCarousel() {
    const carousel = document.querySelector('.carousel');
    if (!carousel) return;
    const track = carousel.querySelector('.carousel-track');
    const slides = carousel.querySelectorAll('.carousel-slide');
    const prevBtn = carousel.querySelector('.carousel-btn.prev');
    const nextBtn = carousel.querySelector('.carousel-btn.next');

    if (!track || slides.length === 0) return;

    let currentSlide = 0;
    const totalSlides = slides.length;

    function goToSlide(index) {
        currentSlide = index;
        track.style.transform = `translateX(${-currentSlide * 100}%)`;
        if (prevBtn) prevBtn.disabled = currentSlide === 0;
        if (nextBtn) nextBtn.disabled = currentSlide === totalSlides - 1;
    }

    prevBtn?.addEventListener('click', () => {
        if (currentSlide > 0) goToSlide(currentSlide - 1);
    });

    nextBtn?.addEventListener('click', () => {
        if (currentSlide < totalSlides - 1) goToSlide(currentSlide + 1);
    });

    let autoPlayInterval = setInterval(() => {
        goToSlide(currentSlide < totalSlides - 1 ? currentSlide + 1 : 0);
    }, 3000);

    carousel.addEventListener('mouseenter', () => clearInterval(autoPlayInterval));
    carousel.addEventListener('mouseleave', () => {
        autoPlayInterval = setInterval(() => {
            goToSlide(currentSlide < totalSlides - 1 ? currentSlide + 1 : 0);
        }, 3000);
    });

    goToSlide(0);
}

// ---------------------------
// VIEW CONTROLS (grid / list)
// ---------------------------
function initViewControls() {
    const viewBtns = document.querySelectorAll('.view-btn');
    const productsGrid = document.getElementById('products-grid');
    if (!viewBtns || !productsGrid) return;

    viewBtns.forEach(btn => {
        btn.addEventListener('click', () => {
            viewBtns.forEach(b => b.classList.remove('active'));
            btn.classList.add('active');
            const view = btn.dataset.view;
            productsGrid.classList.toggle('list-view', view === 'list');
            productsGrid.classList.toggle('grid-view', view !== 'list');
        });
    });
}

// ---------------------------
// QUICK BUTTONS (favorito + add to cart)
// ---------------------------
function initQuickButtons() {
    const quickBtns = document.querySelectorAll('.quick-btn');
    if (!quickBtns) return;
    quickBtns.forEach(btn => {
        btn.addEventListener('click', function (e) {
            e.preventDefault();
            const txt = this.textContent.trim();
            if (txt === '♥') {
                this.style.color = '#ef4444';
                showToast('Produto adicionado aos favoritos!');
            } else if (txt === '+') {
                this.style.background = '#10b981';
                this.textContent = '✓';
                showToast('Produto adicionado ao carrinho!');
                setTimeout(() => {
                    this.style.background = '';
                    this.textContent = '+';
                }, 1200);
            } else {
                // toggle generic
                showToast('Ação realizada');
            }
        });
    });
}

// ---------------------------
// BUY BUTTONS
// ---------------------------
function initBuyButtons() {
    const buyBtns = document.querySelectorAll('.btn-primary');
    if (!buyBtns) return;
    buyBtns.forEach(btn => {
        btn.addEventListener('click', function (e) {
            e.preventDefault();
            const productTitle = this.closest('.product-card')?.querySelector('.product-title')?.textContent || 'Produto';
            showToast(`Produto "${productTitle}" adicionado ao carrinho!`);
            // aqui você pode integrar chamada AJAX para adicionar ao carrinho, se quiser
        });
    });
}

// ---------------------------
// SIZE SELECT
// ---------------------------
function initSizeSelection() {
    const sizeBtns = document.querySelectorAll('.size');
    if (!sizeBtns) return;
    sizeBtns.forEach(size => {
        size.addEventListener('click', function () {
            sizeBtns.forEach(s => s.classList.remove('selected'));
            this.classList.add('selected');
        });
    });
}

// ---------------------------
// TOAST
// ---------------------------
function showToast(message) {
    const existingToast = document.querySelector('.toast');
    if (existingToast) existingToast.remove();

    const toast = document.createElement('div');
    toast.className = 'toast';
    toast.textContent = message;
    toast.style.cssText = [
        'position: fixed',
        'top: 20px',
        'right: 20px',
        'background: #10b981',
        'color: white',
        'padding: 12px 18px',
        'border-radius: 8px',
        'box-shadow: 0 6px 18px rgba(0,0,0,0.12)',
        'z-index: 10000',
        'transform: translateX(120%)',
        'transition: transform .25s ease'
    ].join(';');

    document.body.appendChild(toast);
    requestAnimationFrame(() => toast.style.transform = 'translateX(0)');
    setTimeout(() => {
        toast.style.transform = 'translateX(120%)';
        setTimeout(() => toast.remove(), 250);
    }, 2200);
}

// ---------------------------
// ADDITIONAL STYLES (list view etc.)
// ---------------------------
function injectAdditionalStyles() {
    const additionalStyles = `
    .size.selected { background: var(--primary); border-color: var(--primary); color: white; }
    .list-view { grid-template-columns: 1fr !important; }
    .list-view .product-card { display: flex; align-items: center; gap: 24px; }
    .list-view .product-image { width: 200px; flex-shrink: 0; }
    .list-view .product-info { flex: 1; }
    .list-view .product-footer { justify-content: flex-end; }
    @media (max-width: 768px) {
        .list-view .product-card { flex-direction: column; text-align: center; }
        .list-view .product-image { width: 100%; }
        .list-view .product-footer { justify-content: center; }
    }
    `;
    const styleSheet = document.createElement('style');
    styleSheet.textContent = additionalStyles;
    document.head.appendChild(styleSheet);
}

// ---------------------------
// GALLERY, VARIANTS, FREIGHT, WIRE ACTIONS (mantidos)
// ---------------------------
function initGalleryIfExists() {
    const main = document.getElementById('main-image');
    const thumbs = document.querySelectorAll('.thumb');
    if (!main || !thumbs) return;
    thumbs.forEach(btn => {
        btn.addEventListener('click', () => {
            thumbs.forEach(t => t.classList.remove('is-active'));
            btn.classList.add('is-active');
            const src = btn.getAttribute('data-src');
            if (src) main.src = src;
        });
    });
}

function initVariants() {
    const sizes = document.querySelectorAll('.size');
    sizes.forEach(s => s.addEventListener('click', () => {
        sizes.forEach(i => i.classList.remove('is-selected'));
        s.classList.add('is-selected');
    }));

    const swatches = document.querySelectorAll('.swatch');
    swatches.forEach(w => w.addEventListener('click', () => {
        swatches.forEach(i => i.classList.remove('is-selected'));
        w.classList.add('is-selected');
    }));
}

function initFreight() {
    const button = document.getElementById('calc-frete');
    if (!button) return;
    const cepInput = document.getElementById('cep');
    const result = document.querySelector('.freight-result');
    button.addEventListener('click', () => {
        const destCep = (cepInput.value || '').replace(/\D/g, '');
        if (destCep.length !== 8) {
            result.textContent = 'Informe um CEP válido com 8 dígitos.';
            return;
        }
        const originCep = '01021100';
        const estimate = estimateShipping(originCep, destCep);
        const { pricePAC, daysPAC, priceEXP, daysEXP } = estimate;
        result.innerHTML = `
            <div><strong>Padrão</strong>: ${daysPAC.min}–${daysPAC.max} dias úteis • R$ ${pricePAC.toFixed(2)}</div>
            <div><strong>Expresso</strong>: ${daysEXP.min}–${daysEXP.max} dias úteis • R$ ${priceEXP.toFixed(2)}</div>
        `;
    });
}

function wireActions() {
    const cartBtn = document.getElementById('add-to-cart');
    const favBtn = document.getElementById('save-fav');
    cartBtn?.addEventListener('click', () => showToast('Produto adicionado ao carrinho!'));
    favBtn?.addEventListener('click', () => showToast('Produto salvo nos favoritos!'));
}

// estimateShipping e toast já embutidos (mantidos)
function estimateShipping(originCep, destCep) {
    const prefixO = originCep.slice(0, 3);
    const prefixD = destCep.slice(0, 3);
    const region = (p) => {
        const n = parseInt(p, 10);
        if (n >= 100 && n <= 199) return 'SE';
        if (n >= 200 && n <= 289) return 'SE';
        if (n >= 290 && n <= 299) return 'SE';
        if (n >= 300 && n <= 399) return 'SE';
        if (n >= 400 && n <= 489) return 'NE';
        if (n >= 490 && n <= 569) return 'NE';
        if (n >= 570 && n <= 599) return 'NE';
        if (n >= 600 && n <= 639) return 'NE';
        if (n >= 640 && n <= 659) return 'NE';
        if (n >= 660 && n <= 688) return 'N';
        if (n >= 689 && n <= 692) return 'N';
        if (n >= 693 && n <= 699) return 'N';
        if (n >= 700 && n <= 736) return 'CO';
        if (n >= 737 && n <= 767) return 'CO';
        if (n >= 768 && n <= 779) return 'N';
        if (n >= 780 && n <= 788) return 'CO';
        if (n >= 790 && n <= 799) return 'CO';
        if (n >= 800 && n <= 879) return 'S';
        if (n >= 880 && n <= 999) return 'S';
        return 'SE';
    };

    const regO = region(prefixO);
    const regD = region(prefixD);

    let distanceBand = 1;
    if (regO === regD) distanceBand = 1;
    else if ((regO === 'SE' && regD === 'S') || (regO === 'S' && regD === 'SE') || (regO === 'CO' && (regD === 'SE' || regD === 'S')) || ((regO === 'SE' || regO === 'S') && regD === 'CO')) distanceBand = 2;
    else distanceBand = 3;

    const basePAC = [19.90, 29.90, 39.90][distanceBand - 1];
    const baseEXP = [29.90, 44.90, 59.90][distanceBand - 1];
    const daysPAC = [{min: 2, max: 4}, {min: 4, max: 7}, {min: 7, max: 12}][distanceBand - 1];
    const daysEXP = [{min: 1, max: 2}, {min: 2, max: 4}, {min: 4, max: 7}][distanceBand - 1];
    const jitter = (parseInt(destCep.slice(-1), 10) % 3) * 1.5;

    return {
        pricePAC: basePAC + jitter,
        priceEXP: baseEXP + jitter,
        daysPAC,
        daysEXP
    };
}

// ---------------------------
// Função auxiliar para inicializar busca, existia no seu código.
// Se não existir definimos um stub silencioso para evitar erro.
function initSearchIfExists() {
    if (typeof initSearch === 'function') {
        try { initSearch(); } catch (e) { console.warn('initSearch erro:', e); }
    } else {
        // nada — evita erro quando chamamos initSearch?() no início
    }
}
