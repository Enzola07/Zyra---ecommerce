document.addEventListener('DOMContentLoaded', () => {
    const track = document.querySelector('.carousel-track');
    const slides = Array.from(track.children);
    const nextButton = document.querySelector('.next-arrow');
    const prevButton = document.querySelector('.prev-arrow');
    const scrollbar = document.querySelector('.carousel-scrollbar');
    const scrollbarThumb = document.querySelector('.scrollbar-thumb');
    const viewport = document.querySelector('.carousel-viewport');

    if (!track || !nextButton || !prevButton || !scrollbar || !scrollbarThumb || !viewport) {
        console.error('Um ou mais elementos ESTRUTURAIS do carrossel não foram encontrados!');
        return;
    }

    let itemsPerPage;
    let itemWidthWithGap;
    let slidePhysicalWidth;
    let slideMarginRight;
    let currentIndex = 0;
    const totalItems = slides.length;

    let isDragging = false;
    let dragStartX;
    let initialThumbTranslateXPercent;
    let thumbWidthPercentVal;
    let maxThumbMovableRangePercent;

    function calculateDimensions() {
        if (slides.length === 0) {
            itemsPerPage = 0; itemWidthWithGap = 0; slidePhysicalWidth = 0; slideMarginRight = 0;
            if (track) track.style.transform = 'translateX(0px)';
            if (prevButton) prevButton.disabled = true; if (nextButton) nextButton.disabled = true;
            updateScrollbar(); setDragCapability();
            return;
        }

        const slideStyle = window.getComputedStyle(slides[0]);
        slideMarginRight = parseFloat(slideStyle.marginRight) || 0;
        slidePhysicalWidth = slides[0].offsetWidth;

        itemWidthWithGap = slidePhysicalWidth + slideMarginRight;

        const viewportWidth = viewport.offsetWidth;

        if (itemWidthWithGap > 0 && viewportWidth > 0) {
            itemsPerPage = Math.floor((viewportWidth + slideMarginRight) / itemWidthWithGap);
            if (itemsPerPage === 0 && totalItems > 0) {
                itemsPerPage = 1;
            }
        } else {
            itemsPerPage = totalItems > 0 ? 1 : 0;
        }
        itemsPerPage = Math.max(0, itemsPerPage);
        itemsPerPage = Math.min(itemsPerPage, totalItems);

        const maxPossibleCurrentIndex = Math.max(0, totalItems - itemsPerPage);
        currentIndex = Math.min(currentIndex, maxPossibleCurrentIndex);
        currentIndex = Math.max(0, currentIndex);

        updateCarousel();
        updateScrollbar();
        setDragCapability();
    }

    function updateCarousel() {
        if (slides.length === 0 || itemWidthWithGap === undefined || isNaN(itemWidthWithGap) || itemWidthWithGap <= 0) {
            if (track) track.style.transform = 'translateX(0px)';
            if (prevButton) prevButton.disabled = true; if (nextButton) nextButton.disabled = true;
            return;
        }

        const newTransformValue = -currentIndex * itemWidthWithGap;
        track.style.transform = `translateX(${newTransformValue}px)`;

        prevButton.disabled = currentIndex === 0;
        const lastPossibleStartingIndex = Math.max(0, totalItems - itemsPerPage);
        nextButton.disabled = currentIndex >= lastPossibleStartingIndex || totalItems <= itemsPerPage;
    }

    function updateScrollbar() {
        if (!scrollbarThumb) { console.error("Scrollbar thumb not found in updateScrollbar"); return; }

        if (slides.length === 0) {
            scrollbarThumb.style.width = '100%';
            scrollbarThumb.style.transform = 'translateX(0%)';
            return;
        }

        const effectiveVisibleItems = Math.min(totalItems, itemsPerPage > 0 ? itemsPerPage : 1);

        if (totalItems <= effectiveVisibleItems) {
            thumbWidthPercentVal = 100;
            maxThumbMovableRangePercent = 0;
            scrollbarThumb.style.width = `${thumbWidthPercentVal}%`;
            scrollbarThumb.style.transform = 'translateX(0%)';
            return;
        }

        thumbWidthPercentVal = (effectiveVisibleItems / totalItems) * 100;
        maxThumbMovableRangePercent = 100 - thumbWidthPercentVal;
        scrollbarThumb.style.width = `${thumbWidthPercentVal}%`;

        const maxCarouselIndex = totalItems - effectiveVisibleItems;

        let thumbPositionPercent;

        if (currentIndex >= maxCarouselIndex) {
            thumbPositionPercent = maxThumbMovableRangePercent; // Mover para a direita
        } else if (currentIndex === 0) {
            thumbPositionPercent = 0;
        } else {
            thumbPositionPercent = (currentIndex / maxCarouselIndex) * maxThumbMovableRangePercent;
        }

        thumbPositionPercent = Math.max(0, Math.min(thumbPositionPercent, maxThumbMovableRangePercent));

        scrollbarThumb.style.transform = `translateX(${thumbPositionPercent.toFixed(5)}%)`;
    }

    function setDragCapability() {
        if (!scrollbarThumb) return;
        const canScroll = totalItems > itemsPerPage && itemsPerPage > 0;
        scrollbarThumb.style.cursor = canScroll ? 'grab' : 'default';
    }

    nextButton.addEventListener('click', () => {
        const maxAllowedCurrentIndex = Math.max(0, totalItems - itemsPerPage);
        if (currentIndex < maxAllowedCurrentIndex && totalItems > itemsPerPage) {
            currentIndex++;
            updateCarousel();
            updateScrollbar();
            console.log("Next button clicked, currentIndex:", currentIndex);
        }
    });

    prevButton.addEventListener('click', () => {
        if (currentIndex > 0) {
            currentIndex--;
            updateCarousel();
            updateScrollbar();
            console.log("Previous button clicked, currentIndex:", currentIndex);
        }
    });

    scrollbarThumb.addEventListener('mousedown', (e) => {
        const canScroll = totalItems > itemsPerPage && itemsPerPage > 0;
        if (!canScroll || !scrollbarThumb) return;

        isDragging = true;
        scrollbarThumb.style.cursor = 'grabbing';
        document.body.style.userSelect = 'none';

        dragStartX = e.clientX;
        const currentTransform = scrollbarThumb.style.transform;
        const transformMatch = currentTransform.match(/translateX\(([-0-9.]+)%\)/);
        initialThumbTranslateXPercent = transformMatch ? parseFloat(transformMatch[1]) : 0;

        document.addEventListener('mousemove', handleDragMove);
        document.addEventListener('mouseup', handleDragEnd);
        e.preventDefault();
    });

    function handleDragMove(e) {
        if (!isDragging || !scrollbar || !scrollbarThumb) return;

        const dx = e.clientX - dragStartX;
        const scrollbarPixelWidth = scrollbar.offsetWidth;

        if (scrollbarPixelWidth === 0) return;

        const dxPercent = (dx / scrollbarPixelWidth) * 100;
        let newThumbTranslateXPercent = initialThumbTranslateXPercent + dxPercent;

        newThumbTranslateXPercent = Math.max(0, Math.min(newThumbTranslateXPercent, maxThumbMovableRangePercent));
        scrollbarThumb.style.transform = `translateX(${newThumbTranslateXPercent.toFixed(5)}%)`;

        let scrollProgress = 0;
        if (maxThumbMovableRangePercent > 0) {
            scrollProgress = newThumbTranslateXPercent / maxThumbMovableRangePercent;
        } else {
            scrollProgress = (newThumbTranslateXPercent === 0) ? 0 : 1;
        }
        scrollProgress = Math.max(0, Math.min(1, scrollProgress));

        const maxCarouselIndexForDrag = Math.max(0, totalItems - (itemsPerPage > 0 ? itemsPerPage : 1));
        let targetIndex = Math.round(scrollProgress * maxCarouselIndexForDrag);

        if (newThumbTranslateXPercent >= maxThumbMovableRangePercent - 0.001) {
            targetIndex = maxCarouselIndexForDrag;
        }

        if (currentIndex !== targetIndex) {
            currentIndex = targetIndex;
            updateCarousel();
        }
    }

    function handleDragEnd() {
        if (!isDragging) return;
        isDragging = false;
        if (scrollbarThumb) { setDragCapability(); }
        document.body.style.userSelect = '';
        document.removeEventListener('mousemove', handleDragMove);
        document.removeEventListener('mouseup', handleDragEnd);
        updateScrollbar();
    }

    // Configuração inicial
    if (slides.length > 0) {
        calculateDimensions();
    } else {
        itemsPerPage = 0; itemWidthWithGap = 0;
        if (prevButton) prevButton.disabled = true; if (nextButton) nextButton.disabled = true;
        updateScrollbar(); setDragCapability();
    }

    let resizeTimeout;
    window.addEventListener('resize', () => {
        clearTimeout(resizeTimeout);
        resizeTimeout = setTimeout(() => {
            calculateDimensions();
        }, 250);
    });
});
