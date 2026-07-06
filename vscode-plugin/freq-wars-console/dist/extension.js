/******/ (() => { // webpackBootstrap
/******/ 	"use strict";
/******/ 	var __webpack_modules__ = ([
/* 0 */
/***/ (function(__unused_webpack_module, exports, __webpack_require__) {


var __createBinding = (this && this.__createBinding) || (Object.create ? (function(o, m, k, k2) {
    if (k2 === undefined) k2 = k;
    var desc = Object.getOwnPropertyDescriptor(m, k);
    if (!desc || ("get" in desc ? !m.__esModule : desc.writable || desc.configurable)) {
      desc = { enumerable: true, get: function() { return m[k]; } };
    }
    Object.defineProperty(o, k2, desc);
}) : (function(o, m, k, k2) {
    if (k2 === undefined) k2 = k;
    o[k2] = m[k];
}));
var __setModuleDefault = (this && this.__setModuleDefault) || (Object.create ? (function(o, v) {
    Object.defineProperty(o, "default", { enumerable: true, value: v });
}) : function(o, v) {
    o["default"] = v;
});
var __importStar = (this && this.__importStar) || (function () {
    var ownKeys = function(o) {
        ownKeys = Object.getOwnPropertyNames || function (o) {
            var ar = [];
            for (var k in o) if (Object.prototype.hasOwnProperty.call(o, k)) ar[ar.length] = k;
            return ar;
        };
        return ownKeys(o);
    };
    return function (mod) {
        if (mod && mod.__esModule) return mod;
        var result = {};
        if (mod != null) for (var k = ownKeys(mod), i = 0; i < k.length; i++) if (k[i] !== "default") __createBinding(result, mod, k[i]);
        __setModuleDefault(result, mod);
        return result;
    };
})();
Object.defineProperty(exports, "__esModule", ({ value: true }));
exports.activate = activate;
exports.deactivate = deactivate;
const vscode = __importStar(__webpack_require__(1));
function activate(context) {
    // Регистрируем команду, которую игрок сможет вызвать из палитры (Ctrl+Shift+P)
    let disposable = vscode.commands.registerCommand('freq-wars-console.openRepl', () => {
        const panel = vscode.window.createWebviewPanel('gameRepl', 'REPL Консоль', vscode.ViewColumn.Beside, {
            enableScripts: true,
            retainContextWhenHidden: true // Чтобы редактор не перезагружался при переключении вкладок
        });
        panel.webview.html = getWebviewContent();
    });
    context.subscriptions.push(disposable);
}
function getWebviewContent() {
    return `<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Game REPL</title>
    <!-- Разрешаем загрузку скриптов с CDN и запросы к локальному серверу -->
    <meta http-equiv="Content-Security-Policy" content="default-src 'none'; style-src 'unsafe-inline' https://unpkg.com; font-src https://unpkg.com; script-src 'unsafe-inline' 'unsafe-eval' https://unpkg.com; connect-src ws://localhost:8080 http://localhost:8080;">
    <style>
        /* Используем стандартные цвета VS Code для бесшовного дизайна */
        body { 
            margin: 0; padding: 10px; height: 100vh; display: flex; flex-direction: column; 
            background: var(--vscode-editor-background); 
            color: var(--vscode-editor-foreground);
        }
        #header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 10px; }
       #output { 
    flex: 1; /* Логи занимают всё оставшееся свободное место */
    overflow-y: auto; 
    background: var(--vscode-editorWidget-background); 
    padding: 10px; 
    border: 1px solid var(--vscode-widget-border);
    font-family: var(--vscode-editor-font-family); 
    font-size: 13px; 
    white-space: pre-wrap;
}

/* Стили для разделителя */
#resizer {
    height: 6px;
    cursor: ns-resize; /* Курсор изменения высоты */
    background: transparent;
    margin-top: 4px;
    transition: background 0.2s;
}
#resizer:hover, #resizer:active {
    background: var(--vscode-focusBorder); /* Подсвечиваем цветом темы VS Code при наведении */
}

#editor-container { 
    height: 450px; /* Стартовая высота */
    min-height: 50px; 
    margin-top: 4px; 
    border: 1px solid var(--vscode-widget-border);
}
        .toolbar { margin-top: 5px; display: flex; justify-content: space-between; align-items: center; }
        button { 
            background: var(--vscode-button-background); color: var(--vscode-button-foreground); 
            border: none; padding: 6px 14px; cursor: pointer; font-size: 13px;
        }
        button:hover { background: var(--vscode-button-hoverBackground); }
        .hint { color: var(--vscode-descriptionForeground); font-size: 12px; }
    </style>
</head>
<body>
    <div id="header">
        <strong>Вывод игры</strong>
        <span id="status" style="color:red">Отключено</span>
    </div>
    
 	<div id="output">Ожидание подключения...</div>
    
    <!-- Тот самый ползунок -->
    <div id="resizer"></div>
    
    <!-- Контейнер для Monaco -->
    <div id="editor-container"></div>
    
    <div class="toolbar">
        <span class="hint">Нажми <b>Ctrl + Enter</b> для выполнения кода</span>
        <button id="sendBtn">Выполнить (Run)</button>
    </div>

    <!-- Загружаем Monaco Editor -->
    <script src="https://unpkg.com/monaco-editor@0.45.0/min/vs/loader.js"></script>
    <script>
        const output = document.getElementById('output');
        const status = document.getElementById('status');
        const sendBtn = document.getElementById('sendBtn');

        // Базовые слова для автокомплита
        const JAVA_KEYWORDS = [
            'public', 'private', 'class', 'interface', 'void', 'int', 'boolean', 'double',
            'if', 'else', 'for', 'while', 'return', 'new', 'var', 'import', 'true', 'false', 'null'
        ];

        // 1. Инициализация WebSocket
        const ws = new WebSocket('ws://localhost:8080/ws');
        ws.onopen = () => { status.textContent = 'Подключено'; status.style.color = '#89d185'; };
        ws.onmessage = (event) => {
            output.textContent += '\\n> ' + event.data;
            output.scrollTop = output.scrollHeight;
        };
        ws.onclose = () => { status.textContent = 'Отключено'; status.style.color = '#f48771'; };

        // 2. Инициализация Monaco Editor
        require.config({ paths: { 'vs': 'https://unpkg.com/monaco-editor@0.45.0/min/vs' } });
        require(['vs/editor/editor.main'], function () {
            
            // Регистрируем наш умный автокомплит
            monaco.languages.registerCompletionItemProvider('java', {
                triggerCharacters: ['.', ' '],
                provideCompletionItems: async (model, position) => {
                    const code = model.getValue();
                    const wordInfo = model.getWordUntilPosition(position);
                    
                    const textUntilPosition = model.getValueInRange({
                        startLineNumber: position.lineNumber,
                        startColumn: 1,
                        endLineNumber: position.lineNumber,
                        endColumn: wordInfo.startColumn
                    });
                    const isAfterDot = textUntilPosition.trim().endsWith('.');

                    let items = [];

                    // Запрашиваем JShell из игры
                    try {
                        const res = await fetch('http://localhost:8080/complete', {
                            method: 'POST',
                            headers: { 'Content-Type': 'application/json' },
                            body: JSON.stringify({ code, position })
                        });
                        if (res.ok) {
                            const data = await res.json();
                            items = data.map(item => ({
                                label: item.label,
                                kind: monaco.languages.CompletionItemKind[item.kind] || monaco.languages.CompletionItemKind.Property,
                                insertText: item.insertText,
                                insertTextRules: item.insertText.includes('$') ? 4 : 0
                            }));
                        }
                    } catch (err) {
                        console.error("Нет связи с игрой для автокомплита", err);
                    }

                    // Подмешиваем ключевые слова, если не после точки
                    if (!isAfterDot) {
                        const keywordItems = JAVA_KEYWORDS.map(kw => ({
                            label: kw,
                            kind: monaco.languages.CompletionItemKind.Keyword,
                            insertText: kw
                        }));
                        items = items.concat(keywordItems);
                    }

                    return { suggestions: items };
                }
            });

            // Создаем сам редактор
            window.editor = monaco.editor.create(document.getElementById('editor-container'), {
                value: '// factory.spawn();',
                language: 'java',
                theme: 'vs-dark', // Можно настроить считывание текущей темы VS Code, но пока оставим так
                minimap: { enabled: false },
                automaticLayout: true,
                fontSize: 13,
                scrollBeyondLastLine: false
            });

            // Назначаем горячую клавишу Ctrl+Enter (или Cmd+Enter) на отправку
            window.editor.addCommand(monaco.KeyMod.CtrlCmd | monaco.KeyCode.Enter, function() {
                sendCode();
            });
        });

        // 3. Логика отправки кода
        function sendCode() {
            if (!window.editor) return;
            const code = window.editor.getValue();
            if (code.trim() !== '' && ws.readyState === WebSocket.OPEN) {
                output.textContent += '\\n[Выполняю]:\\n' + code;
                output.scrollTop = output.scrollHeight;
                ws.send(code);
                window.editor.setValue(''); // Очищаем редактор после отправки
            }
        }

        sendBtn.addEventListener('click', sendCode);

		// --- Логика изменения размеров панелей (Splitter) ---
const resizer = document.getElementById('resizer');
const editorContainer = document.getElementById('editor-container');
let isResizing = false;

resizer.addEventListener('mousedown', function(e) {
    isResizing = true;
    // Меняем курсор для всего документа, чтобы он не "мигал", если мышка соскочит с разделителя
    document.body.style.cursor = 'ns-resize'; 
});

document.addEventListener('mousemove', function(e) {
    if (!isResizing) return;
    
    // Вычисляем новую высоту: 
    // Берем общую высоту окна, вычитаем позицию мыши и высоту нижнего тулбара (~40px)
    let newHeight = document.body.clientHeight - e.clientY - 40; 
    
    // Ограничиваем, чтобы нельзя было схлопнуть логи или редактор в ноль
    if (newHeight > 50 && newHeight < document.body.clientHeight - 100) {
        editorContainer.style.height = newHeight + 'px';
    }
});

document.addEventListener('mouseup', function(e) {
    if (isResizing) {
        isResizing = false;
        document.body.style.cursor = 'default';
        
        // Обязательно просим Monaco перерисоваться после изменения высоты!
        if (window.editor) {
            window.editor.layout();
        }
    }
});
    </script>
</body>
</html>`;
}
function deactivate() { }


/***/ }),
/* 1 */
/***/ ((module) => {

module.exports = require("vscode");

/***/ })
/******/ 	]);
/************************************************************************/
/******/ 	// The module cache
/******/ 	const __webpack_module_cache__ = {};
/******/ 	
/******/ 	// The require function
/******/ 	function __webpack_require__(moduleId) {
/******/ 		// Check if module is in cache
/******/ 		const cachedModule = __webpack_module_cache__[moduleId];
/******/ 		if (cachedModule !== undefined) {
/******/ 			return cachedModule.exports;
/******/ 		}
/******/ 		// Create a new module (and put it into the cache)
/******/ 		const module = __webpack_module_cache__[moduleId] = {
/******/ 			// no module.id needed
/******/ 			// no module.loaded needed
/******/ 			exports: {}
/******/ 		};
/******/ 	
/******/ 		// Execute the module function
/******/ 		__webpack_modules__[moduleId].call(module.exports, module, module.exports, __webpack_require__);
/******/ 	
/******/ 		// Return the exports of the module
/******/ 		return module.exports;
/******/ 	}
/******/ 	
/************************************************************************/
/******/ 	
/******/ 	// startup
/******/ 	// Load entry module and return exports
/******/ 	// This entry module is referenced by other modules so it can't be inlined
/******/ 	let __webpack_exports__ = __webpack_require__(0);
/******/ 	module.exports = __webpack_exports__;
/******/ 	
/******/ })()
;
//# sourceMappingURL=extension.js.map