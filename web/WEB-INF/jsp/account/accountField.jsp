<h3>Account Information</h3>

<table>
    <tr>
        <td>First name:</td>
        <td><input type="text" name="firstName" value="${sessionScope.loginAccount.firstName}" /></td>
    </tr>
    <tr>
        <td>Last name:</td>
        <td><input type="text" name="lastName" value="${sessionScope.loginAccount.lastName}" /></td>
    </tr>
    <tr>
        <td>Email:</td>
        <td><input type="email" size="40" name="email" value="${sessionScope.loginAccount.email}" /></td>
    </tr>
    <tr>
        <td>Phone:</td>
        <td><input type="text" name="phone" value="${sessionScope.loginAccount.phone}" /></td>
    </tr>
    <tr>
        <td>Address 1:</td>
        <td><input type="text" size="40" name="address1" value="${sessionScope.loginAccount.address1}" /></td>
    </tr>
    <tr>
        <td>Address 2:</td>
        <td><input type="text" size="40" name="address2" value="${sessionScope.loginAccount.address2}" /></td>
    </tr>
    <tr>
        <td>City:</td>
        <td><input type="text" name="city" value="${sessionScope.loginAccount.city}" /></td>
    </tr>
    <tr>
        <td>State:</td>
        <td><input type="text" size="4" name="state" value="${sessionScope.loginAccount.state}" /></td>
    </tr>
    <tr>
        <td>Zip:</td>
        <td><input type="text" size="10" name="zip" value="${sessionScope.loginAccount.zip}" /></td>
    </tr>
    <tr>
        <td>Country:</td>
        <td><input type="text" size="15" name="country" value="${sessionScope.loginAccount.country}" /></td>
    </tr>
</table>

<h3>Profile Information</h3>

<table>
    <tr>
        <td>Language Preference:</td>
        <td>
            <select name="languagePreference">
                <option value="en_US" ${sessionScope.loginAccount.languagePreference eq 'en_US' ? 'selected' : ''}>English</option>
                <option value="zh_CN" ${sessionScope.loginAccount.languagePreference eq 'zh_CN' ? 'selected' : ''}>中文</option>
            </select>
        </td>
    </tr>
    <tr>
        <td>Favourite Category:</td>
        <td>
            <select name="favouriteCategoryId">
                <option value="FISH" ${sessionScope.loginAccount.favouriteCategoryId eq 'FISH' ? 'selected' : ''}>Fish</option>
                <option value="DOGS" ${sessionScope.loginAccount.favouriteCategoryId eq 'DOGS' ? 'selected' : ''}>Dogs</option>
                <option value="REPTILES" ${sessionScope.loginAccount.favouriteCategoryId eq 'REPTILES' ? 'selected' : ''}>Reptiles</option>
                <option value="CATS" ${sessionScope.loginAccount.favouriteCategoryId eq 'CATS' ? 'selected' : ''}>Cats</option>
                <option value="BIRDS" ${sessionScope.loginAccount.favouriteCategoryId eq 'BIRDS' ? 'selected' : ''}>Birds</option>
            </select>
        </td>
    </tr>
    <tr>
        <td>Enable MyList</td>
        <td><input type="checkbox" name="listOption" ${sessionScope.loginAccount.listOption ? 'checked' : ''} value="true" /></td>
    </tr>
    <tr>
        <td>Enable MyBanner</td>
        <td><input type="checkbox" name="bannerOption" ${sessionScope.loginAccount.bannerOption ? 'checked' : ''} value="true" /></td>
    </tr>
</table>
