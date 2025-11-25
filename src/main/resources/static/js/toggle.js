/**
 *  トグルスイッチのスクリプト
 */
(function () {
       const toggleSwitch = document.getElementById("toggleSwitch");
       const statusText = document.getElementById("statusText");

       // 初期状態の取得
       fetch("/employees/api/settings")
           .then(res => res.json())
           .then(enabled => {
               toggleSwitch.checked = enabled;
               statusText.textContent = enabled ? "ON" : "OFF";
           });

       // スイッチ切り替えイベント
       toggleSwitch.addEventListener("change", () => {
           const enabled = toggleSwitch.checked;
           fetch("/employees/api/settings/toggle", {
               method: "POST",
               headers: { "Content-Type": "application/json" },
               body: JSON.stringify(enabled)
           })
           .then(res => res.json())
           .then(newState => {
               statusText.textContent = newState ? "ON" : "OFF";
           })
           .catch(err => {
               console.error("エラー:", err);
               statusText.textContent = "エラー発生";
           });
       });
})();