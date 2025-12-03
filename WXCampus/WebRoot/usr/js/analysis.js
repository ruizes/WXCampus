$(document).ready(function() {
    // 页面加载完成后的初始化操作
    init();
});

function init() {
    // 为推荐商品项添加点击事件
    $('.recommendation-item').click(function() {
        // 获取商品ID
        var itemId = $(this).data('item-id');
        if (itemId) {
            // 跳转到商品详情页面
            window.location.href = '../shop/item_detail.html?id=' + itemId;
        }
    });
    
    // 初始化页面动画效果
    initAnimations();
}

function initAnimations() {
    // 为统计卡片添加悬停效果
    $('.stat-card').hover(function() {
        $(this).css('transform', 'translateY(-5px)');
        $(this).css('box-shadow', '0 4px 16px rgba(0, 0, 0, 0.15)');
    }, function() {
        $(this).css('transform', 'translateY(0)');
        $(this).css('box-shadow', '0 2px 8px rgba(0, 0, 0, 0.1)');
    });
    
    // 为推荐商品项添加悬停效果
    $('.recommendation-item').hover(function() {
        $(this).css('transform', 'translateY(-5px)');
        $(this).css('box-shadow', '0 4px 16px rgba(0, 0, 0, 0.15)');
    }, function() {
        $(this).css('transform', 'translateY(0)');
        $(this).css('box-shadow', '0 2px 8px rgba(0, 0, 0, 0.1)');
    });
    
    // 页面加载时的淡入效果
    $('.analysis-container').fadeIn(500);
}

// 刷新页面数据
function refreshData() {
    window.location.reload();
}

// 跳转到订单页面
function goToTrades() {
    window.location.href = 'trades.html';
}

// 跳转到收藏页面
function goToFavorites() {
    window.location.href = 'itemstar.html';
}