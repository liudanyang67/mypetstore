$(function() {
    var popup = $('#productHoverTip');

    var mouse = { x: 0, y: 0 };
    $(document).on('mousemove', function (e) {
        mouse.x = e.pageX;
        mouse.y = e.pageY;
    });

    $(document).on('mouseenter', 'map[name="estoremap"] area[href*="categoryId"]', function(e) {
        mouse.x = e.pageX;
        mouse.y = e.pageY;

        var href = $(this).attr('href');
        if (href && href.indexOf('categoryId=') !== -1) {
            var categoryId = href.split('categoryId=')[1];
            if (categoryId) {
                showProductPopup(categoryId);
            }
        }
    });

    $(document).on('mouseleave', 'map[name="estoremap"] area[href*="categoryId"]', function() {
        hideProductPopup();
    });

    function showProductPopup(categoryId) {
        popup.html('<div class="loading">Loading...</div>').show();
        positionPopup();

        $.ajax({
            url: 'productInfo',
            type: 'GET',
            data: { categoryId: categoryId },
            dataType: 'json',
            success: function(data) {
                if (data && data.length > 0) {
                    var html = '<h4>Category: ' + categoryId + '</h4><div class="ht-product-list">';
                    $.each(data, function(index, product) {
                        html += '<div class="ht-product-item">' +
                            '<span class="ht-product-id">' + product.productId + '</span>' +
                            '<span class="ht-product-name">' + product.name + '</span>' +
                            '</div>';
                    });
                    html += '</div>';
                    popup.html(html);
                } else {
                    popup.html('<div class="no-products">No products found</div>');
                }
                positionPopup();
            },
            error: function() {
                popup.html('<div class="error">Failed to load product information</div>');
                positionPopup();
            }
        });
    }

    function positionPopup() {
        if (!popup.is(':visible')) return;

        var x = mouse.x,
            y = mouse.y,
            winW = $(window).width(),
            winH = $(window).height(),
            popW = popup.outerWidth(),
            popH = popup.outerHeight(),
            scrollLeft = $(window).scrollLeft(),
            scrollTop = $(window).scrollTop();

        var left = x + 10;
        var top = y + 10;

        // 检查是否超出窗口边界，如果超出则调整到另一侧
        if (left + popW > winW) {
            left = x - popW - 5;
        }
        if (top + popH > winH + scrollTop) {
            top = y - popH - 5;
        }

        if (left < scrollLeft) {
            left = scrollLeft + 5;
        }

        if (top < scrollTop) {
            top = scrollTop + 5;
        }

        popup.css({
            top: top + 'px',
            left: left + 'px',
            position: 'absolute'
        });
    }


    function hideProductPopup() {
        popup.hide();
    }
});
