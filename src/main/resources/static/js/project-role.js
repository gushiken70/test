 
console.log("project-role.js 読み込まれました！");
const projectRoles = {
	
	"なし":[{erole:" ",desc:" "}],
	
    "プロジェクト管理": [
        {erole:"プロジェクトマネジメント(level5)", desc:"プロジェクトの計画⽴案、⼯程管理、および外部との交渉・調整などを⾏う。優先順位付け、関係部⾨との調整、およびプロジェクト・チームが正しい⽬標に集中するための全般的な管理を担当する。"},
        {erole:"品質マネジメント(level5)", desc:"プロジェクトおよびシステムの品質に対する定義・測定・評価を⾏う品質管理を担当する。また、テストプロセスや⼿法の⽴案・標準化も担当する。"},
		{erole:"移行管理(level5)", desc:"本番環境への移⾏に責任を持つ。移⾏計画を⽴案し、適切に実施されることを保証し、問題や進捗を管理を担当する。"},
		{erole:"リソースマネジメント(level4)", desc:"組織の要員構成の検討やチーム編成、ベンダコントロール、外注管理等の⼈的リソース管理、および、⾒積り、予算管理、利益・コスト管理や契約関係等の資源管理を担当する。"}
    ],
    "設計": [
        {erole:"ソフトウェアアーキテクチャ設計A(基本設計)(level5)", desc:"⼤規模システム、またはデータ連携が複雑なシステムや⾼いサービスレベルが要求されるシステムを対象に、ソフトウェアの構造および利⽤技術に責任を持って作業をリードし、ソフトウェア構造の設計、実現可能性の検証、設計指針の提⽰、および成果物の指⽰を⾏う。"},
		{erole:"ソフトウェアアーキテクチャ設計B(基本設計)(level4)", desc:"⽐較的⼩規模なシステムを対象に、技術の選定・ソフトウェア構造の決定・設計チーム（数⼈程度）のリードを⾏う。"},
		{erole:"アプリケーション設計A(詳細設計)(level3)", desc:"ソフトウェアに対する要求を、実装環境で実現するための設計作業を⾏う。コンポーネントの⼊出⼒設計や設計⽂書作成も含まれる。"},
		{erole:"アプリケーション設計B(詳細設計)(level3)", desc:"基本設計やアーキテクチャ⽅針に従って、上位者の指⽰のもとに、機能レベルの詳細設計（モジュール設計、クラス設計など）を⾏う。"}
    ],
    "実装": [
        {erole:"デベロッパA(level3)", desc:"特定のプログラミング⾔語について、⾼度な技術を使⽤した実装を⾏う。また、デバッグやチューニングも担当する。"},
        {erole:"デベロッパB(level2)", desc:"プログラミング⾔語を利⽤して、モジュール・ファンクション・サブルーチンの実装および単体テストを⾏う。"},
		{erole:"テスティングA(level3)", desc:"テスト仕様書の設計、テストの実装、セットアップと実⾏、テスト結果の収集を担当する。"},
		{erole:"テスティングB(level2)", desc:"テストの実装、セットアップと実⾏、テスト結果の収集を担当する。"}
    ],
    "テクニカルサポートデスク": [
        {erole:"テクニカルサポートA(level5)", desc:"運⽤中のシステムに関して、障害や質問などユーザからの問い合わせ対応と、トラブル解決を⾏う。また、システムを円滑に運⽤するためのユーザへの説明、指導を担当する。"},
        {erole:"テクニカルサポートB(level4)", desc:"運⽤中のシステムに関して、障害や質問などユーザからの問い合わせ対応と、トラブル解決を⾏う。"}
    ]
};
 
function showRoles(projectType) {
    const eroleBox = document.getElementById('eroleBox');
    const eroleSelect = document.getElementById('eroleSelect');
    const eroleDesc = document.getElementById('eroleDesc');
 
    eroleBox.style.display = "block";
    eroleSelect.innerHTML = "";
    eroleDesc.textContent = "";
 
    projectRoles[projectType].forEach(item => {
        const opt = document.createElement("option");
        opt.value = item.erole;
        opt.textContent = item.erole;
        eroleSelect.appendChild(opt);
    });
 
    eroleDesc.textContent = projectRoles[projectType][0].desc;
}
 
function showRoleDesc() {
    const projectType = document.querySelector('input[name="projectType"]:checked').value;
    const erole = document.getElementById('eroleSelect').value;
    const desc = projectRoles[projectType].find(item => item.erole === erole).desc;
    document.getElementById('eroleDesc').textContent = desc;
}
 
// 開発経験年数セレクトボックス自動生成
const yearsSelect = document.querySelector('select[name="years"]');
 
if (yearsSelect) {
    // 0〜30年までの選択肢を生成
    for (let i = 0; i <= 30; i++) {
        const option = document.createElement('option');
        option.value = i;
        option.textContent = i + '年';
        yearsSelect.appendChild(option);
    }
}
 

// ============================================
// 編集画面初期化（既存値を選択済みにする）
// ============================================
 
// HTML側で Thymeleaf から渡された値

 
/*document.addEventListener('DOMContentLoaded', function() {
    // 職種ラジオを選択
    if (existingProjectType) {
        const radio = document.querySelector(`input[name="projectType"][value="${existingProjectType}"]`);
        if (radio) radio.checked = true;
 
        // 選んだ職種の役割を生成
        showRoles(existingProjectType);
 
        // 既存の役割を選択
        if (existingRole) {
            const eroleSelect = document.getElementById('eroleSelect');
            eroleSelect.value = existingRole;
            showRoleDesc();
        }
    }
 
    // 開発年数を選択
    if (existingYears !== '' && existingYears !== null) {
        const yearsSelect = document.querySelector('select[name="years"]');
        if (yearsSelect) yearsSelect.value = existingYears;
    }
});*/