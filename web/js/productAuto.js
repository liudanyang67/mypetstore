
$(function (){
    $('#keyword').on('keyup',function (){
       var keyword=$(this).val();
       if(keyword!==''&&keyword!==null) {
           $.ajax({
               type: 'GET',
               url: '/productAutoComplete?term=' + keyword,
               success: function (data) {
                   var productListHTML = '';
                   for (var i = 0; i < data.length; i++) {
                       productListHTML += '<li class=\"productAutoItem\" data-productId="' ;
                       productListHTML +=data[i].id;
                       productListHTML += '">';
                       productListHTML += data[i].label;
                       productListHTML += '</li>'
                   }
                   $('#productAutoList').html(productListHTML);
                   $('#productAutoComplete').show();
               },
               error: function (errorMsg) {
                   // 请求失败处理
               }
           })
       }else{
           $('#productAutoComplete').hide();
       }
    });

    $(document).on('click','.productAutoItem',function (){
       var productId=$(this).data('productid');
        $('#productAutoComplete').hide();
        $('#keyword').val('');
       window.location.href='/productForm?productId='+productId;
    });

    $('#productAutoComplete').on('mouseleave',function (){
        $(this).hide();
        $('#keyword').val('');
    });
});