async function submitUserselfUpdate() {
    const form = document.getElementById('userselfUpdateForm');
    if (form.dataset.submitting === 'true') return;
    for (const name of ['loginPw', 'phone', 'email']) {
        const input = form.elements[name];
        if (Array.from(input.value).length > 50) {
            alert('패스워드, 전화, 이메일은 각각 50자 이내로 입력하세요.');
            input.focus();
            return;
        }
    }
    const password = form.elements.loginPw;
    if (password.value && !password.value.trim()) {
        alert('패스워드는 공백만으로 설정할 수 없습니다.');
        password.focus();
        return;
    }
    if (!form.reportValidity()) return;
    form.action = contextPath + '/userself/doUpdate';
    await saveFormAsync(form);
}