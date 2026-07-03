$(function() {
    var $username = $('#username');
    var $password = $('#password');
    var $repeatedPassword = $('#repeatedPassword');
    var $submitBtn = $('input[type="submit"]');
    var $userMsg = $('#userMsg');

    // 禁用密码输入框和提交按钮初始状态
    $password.prop('disabled', true);
    $repeatedPassword.prop('disabled', true);
    $submitBtn.prop('disabled', true);

    $username.on('input', function() {
        var username = $.trim($(this).val());

        if (username.length < 3) {
            $userMsg.text('用户名至少需要3个字符').css('color', 'red').show();
            $password.prop('disabled', true);
            $repeatedPassword.prop('disabled', true);
            $submitBtn.prop('disabled', true);
            return;
        }

        $.ajax({
            url: 'checkAccount',
            type: 'GET',
            data: {username: username},
            dataType: 'json',
            success: function(response) {
                if (response.exist) {
                    $userMsg.text('用户名已存在').css('color', 'red').show();
                    $password.prop('disabled', true);
                    $repeatedPassword.prop('disabled', true);
                    $submitBtn.prop('disabled', true);
                } else {
                    $userMsg.text('用户名可用').css('color', 'green').show();
                    $password.prop('disabled', false);
                    $repeatedPassword.prop('disabled', false);
                }
            },
            error: function() {
                $userMsg.text('验证失败，请重试').css('color', 'red').show();
                $password.prop('disabled', true);
                $repeatedPassword.prop('disabled', true);
                $submitBtn.prop('disabled', true);
            }
        });
    });

    $repeatedPassword.on('input', function() {
        var password = $password.val();
        var repeatedPassword = $(this).val();

        if (password === repeatedPassword && password !== '') {
            $submitBtn.prop('disabled', false);
        } else {
            $submitBtn.prop('disabled', true);
        }
    });

    $('#regForm').on('submit', function(e) {
        var username = $username.val();
        if ($userMsg.text() === '用户名已存在') {
            e.preventDefault();
            alert('用户名已存在，请更换用户名');
            return false;
        }
    });
});

