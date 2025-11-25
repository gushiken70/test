(function () {
    const labels = document.querySelectorAll(".item-label");

    labels.forEach(label => {
        const toolName = label.getAttribute("data-tool-name");
        const toggleSwitch = label.querySelector(".toggleSwitch");
        const statusText = label.querySelector(".status");

        if (!toggleSwitch || !statusText) {
            console.warn(`要素が見つかりません: ${toolName}`);
            return;
        }

		// 初期状態の取得
		fetch(`/masters/tool/settings/${encodeURIComponent(toolName)}`)
		    .then(res => res.json())
		    .then(enabled => {
		        toggleSwitch.checked = enabled;
		        statusText.textContent = enabled ? "ON" : "OFF";
		    })
		    .catch(() => {
		        statusText.textContent = "読み込み失敗";
		    });

		// スイッチ切り替えイベント
		toggleSwitch.addEventListener("change", () => {
		    const enabled = toggleSwitch.checked;
		    fetch(`/masters/tool/settings/${encodeURIComponent(toolName)}/toggle`, {
		        method: "POST",
		        headers: { "Content-Type": "application/json" },
		        body: JSON.stringify(enabled)
		    })
		        .then(res => res.json())
		        .then(newState => {
		            statusText.textContent = newState ? "ON" : "OFF";
		        })
		        .catch(err => {
		            console.error(`エラー (${toolName}):`, err);
		            statusText.textContent = "エラー発生";
		        });
		});
    });
})();