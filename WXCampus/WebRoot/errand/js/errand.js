function goBack(){
    window.history.back();
}

function goToPublish(type){
    if(type){
        window.location.href = '/errand/publish?type=' + encodeURIComponent(type);
    }else{
        window.location.href = '/errand/publish';
    }
}

function goToOrders(){
    window.location.href = '/errand/orders';
}

function goToOrderDetail(orderId){
    window.location.href = '/errand/orderDetail/' + orderId;
}

function goToPendingOrders(){
    window.location.href = '/errand/pendingOrders';
}

function getUrlParam(name){
    var reg = new RegExp("(^|&)" + name + "=([^&]*)(&|$)");
    var r = window.location.search.substr(1).match(reg);
    if(r != null) return decodeURIComponent(r[2]);
    return null;
}

function submitOrder(){
    var type = $('#type').val();
    var title = $('#title').val();
    var description = $('#description').val();
    var reward = $('#reward').val();
    var pickupLocation = $('#pickupLocation').val();
    var deliveryLocation = $('#deliveryLocation').val();
    var contactName = $('#contactName').val();
    var contactTel = $('#contactTel').val();
    
    if(!title || title.trim() == ''){
        alert('请输入订单标题');
        return;
    }
    if(!description || description.trim() == ''){
        alert('请输入详细描述');
        return;
    }
    if(!reward || parseFloat(reward) < 5){
        alert('赏金金额最低为5元');
        return;
    }
    if(!pickupLocation || pickupLocation.trim() == ''){
        alert('请输入取货地点');
        return;
    }
    if(!deliveryLocation || deliveryLocation.trim() == ''){
        alert('请输入送货地点');
        return;
    }
    if(!contactName || contactName.trim() == ''){
        alert('请输入联系人姓名');
        return;
    }
    if(!contactTel || contactTel.trim() == ''){
        alert('请输入联系电话');
        return;
    }
    
    var data = {
        type: type,
        title: title,
        description: description,
        reward: reward,
        pickupLocation: pickupLocation,
        deliveryLocation: deliveryLocation,
        contactName: contactName,
        contactTel: contactTel
    };
    
    var pickupLat = $('#pickupLat').val();
    var pickupLng = $('#pickupLng').val();
    var deliveryLat = $('#deliveryLat').val();
    var deliveryLng = $('#deliveryLng').val();
    
    if(pickupLat && pickupLng){
        data.pickupLat = pickupLat;
        data.pickupLng = pickupLng;
    }
    if(deliveryLat && deliveryLng){
        data.deliveryLat = deliveryLat;
        data.deliveryLng = deliveryLng;
    }
    
    $.ajax({
        url: '/errand/submitOrder',
        type: 'POST',
        data: data,
        success: function(res){
            if(res.Msg == 'OK'){
                alert('订单发布成功！');
                window.location.href = '/errand/orders';
            }else{
                alert(res.Msg);
            }
        },
        error: function(){
            alert('发布失败，请稍后重试');
        }
    });
}

function acceptOrder(orderId){
    if(!confirm('确定要接这个订单吗？')){
        return;
    }
    
    $.ajax({
        url: '/errand/acceptOrder',
        type: 'POST',
        data: {orderId: orderId},
        success: function(res){
            if(res.Msg == 'OK'){
                alert('接单成功！');
                window.location.href = '/errand/orderDetail/' + orderId;
            }else{
                alert(res.Msg);
            }
        },
        error: function(){
            alert('接单失败，请稍后重试');
        }
    });
}

function completeOrder(orderId){
    if(!confirm('确定要完成这个订单吗？')){
        return;
    }
    
    $.ajax({
        url: '/errand/completeOrder',
        type: 'POST',
        data: {orderId: orderId},
        success: function(res){
            if(res.Msg == 'OK'){
                alert('订单已完成！');
                window.location.reload();
            }else{
                alert(res.Msg);
            }
        },
        error: function(){
            alert('操作失败，请稍后重试');
        }
    });
}

function cancelOrder(orderId){
    if(!confirm('确定要取消这个订单吗？')){
        return;
    }
    
    $.ajax({
        url: '/errand/cancelOrder',
        type: 'POST',
        data: {orderId: orderId},
        success: function(res){
            if(res.Msg == 'OK'){
                alert('订单已取消！');
                window.location.reload();
            }else{
                alert(res.Msg);
            }
        },
        error: function(){
            alert('操作失败，请稍后重试');
        }
    });
}

function updateReward(orderId){
    var newReward = $('#newReward').val();
    if(!newReward || parseFloat(newReward) < 5){
        alert('赏金金额最低为5元');
        return;
    }
    
    $.ajax({
        url: '/errand/updateReward',
        type: 'POST',
        data: {orderId: orderId, newReward: newReward},
        success: function(res){
            if(res.Msg == 'OK'){
                alert('赏金更新成功！');
                hideUpdateRewardModal();
                window.location.reload();
            }else{
                alert(res.Msg);
            }
        },
        error: function(){
            alert('操作失败，请稍后重试');
        }
    });
}

function getLocation(type){
    if(navigator.geolocation){
        navigator.geolocation.getCurrentPosition(
            function(position){
                var lat = position.coords.latitude;
                var lng = position.coords.longitude;
                
                if(type == 'pickup'){
                    $('#pickupLat').val(lat);
                    $('#pickupLng').val(lng);
                    $('#pickupLocation').val('当前位置 (' + lat.toFixed(6) + ', ' + lng.toFixed(6) + ')');
                }else{
                    $('#deliveryLat').val(lat);
                    $('#deliveryLng').val(lng);
                    $('#deliveryLocation').val('当前位置 (' + lat.toFixed(6) + ', ' + lng.toFixed(6) + ')');
                }
                
                alert('位置获取成功！');
            },
            function(error){
                var errorMsg = '';
                switch(error.code){
                    case error.PERMISSION_DENIED:
                        errorMsg = '用户拒绝对获取地理位置的请求';
                        break;
                    case error.POSITION_UNAVAILABLE:
                        errorMsg = '位置信息是不可用的';
                        break;
                    case error.TIMEOUT:
                        errorMsg = '请求用户地理位置超时';
                        break;
                    default:
                        errorMsg = '获取位置失败';
                        break;
                }
                alert(errorMsg);
            },
            {
                enableHighAccuracy: true,
                timeout: 10000,
                maximumAge: 0
            }
        );
    }else{
        alert('您的浏览器不支持地理定位');
    }
}

function startLocationTracking(orderId){
    if(!navigator.geolocation){
        alert('您的浏览器不支持地理定位');
        return;
    }
    
    var trackingInterval = setInterval(function(){
        navigator.geolocation.getCurrentPosition(
            function(position){
                var lat = position.coords.latitude;
                var lng = position.coords.longitude;
                
                $.ajax({
                    url: '/errand/addTrackPoint',
                    type: 'POST',
                    data: {
                        orderId: orderId,
                        latitude: lat,
                        longitude: lng
                    },
                    success: function(res){
                        if(res.Msg != 'OK'){
                            console.log('位置上传失败: ' + res.Msg);
                        }
                    },
                    error: function(){
                        console.log('位置上传失败');
                    }
                });
            },
            function(error){
                console.log('获取位置失败: ' + error.message);
            },
            {
                enableHighAccuracy: true,
                timeout: 10000,
                maximumAge: 0
            }
        );
    }, 30000);
    
    return trackingInterval;
}

function refreshOrderStatus(orderId){
    setInterval(function(){
        $.ajax({
            url: '/errand/getOrderTracksAjax',
            type: 'GET',
            data: {orderId: orderId},
            success: function(data){
                if(data.tracks && data.tracks.length > 0){
                    console.log('获取到 ' + data.tracks.length + ' 个轨迹点');
                }
            }
        });
    }, 30000);
}
