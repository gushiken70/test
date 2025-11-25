/** 2025.10.17 
 *  ツール/言語/OS/DBのマスタ削除用スクリプト
 */

function passCheck(button) {
    const id = button.getAttribute("data-id");
    const input = window.prompt("削除コードを入力してください", "");

    if (input !== null && input.trim() !== "") {
        fetch(`/masters/delete-techmaster/${id}/${input}`)
            .then(response => response.json())
            .then(result => {
                if (result === true) {
                    alert("削除しました");
                    location.reload(); // またはリダイレクトなど
                } else {
                    alert(" '削除コードが違います'");
                }
            })
            .catch(error => {
                alert("通信エラーが発生しました");
                console.error(error);
            });
    } else {
        alert("削除コードが入力されていません");
    }
}