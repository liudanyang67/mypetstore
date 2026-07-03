$(function (){
    $(document).on('blur','.qty-input',function (){
        var $this=$(this),
            itemId=$this.data('item-id'),
            qty=$this.val();
        $.post('updateCartAjax',{itemId:itemId,quantity:qty},function (json){
            if(json.ok){
                $('#cartSubTotal').text(json.subTotal);
                var idx = $this.closest('tr').data('idx');
                $('#t_' +idx).text(json.totalPrice);
            }else{
                location.reload();
            }
        },'json');
    });
});