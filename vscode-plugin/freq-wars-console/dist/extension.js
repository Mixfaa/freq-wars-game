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
const fs = __importStar(__webpack_require__(2));
const path = __importStar(__webpack_require__(3));
const debugChannel = vscode.window.createOutputChannel("Freq-Wars Console Debug");
function findFileRecursive(dir, fileName) {
    try {
        const files = fs.readdirSync(dir);
        for (const file of files) {
            if (file === 'node_modules' || file === '.git' || file === '.gradle' || file === 'build' || file === 'out') {
                continue;
            }
            const fullPath = path.join(dir, file);
            const stat = fs.statSync(fullPath);
            if (stat.isDirectory()) {
                const res = findFileRecursive(fullPath, fileName);
                if (res)
                    return res;
            }
            else if (file === fileName) {
                return fullPath;
            }
        }
    }
    catch (err) {
        // ignore
    }
    return null;
}
function activate(context) {
    let activeReplPanel = null;
    // Регистрируем команду отправки кода из нативного редактора
    let sendToReplDisposable = vscode.commands.registerCommand('freq-wars-console.sendToRepl', () => {
        const editor = vscode.window.activeTextEditor;
        if (!editor)
            return;
        let code = editor.document.getText(editor.selection);
        if (!code) {
            // Если ничего не выделено, берем текущую строку
            const line = editor.document.lineAt(editor.selection.active.line);
            code = line.text;
        }
        if (code && activeReplPanel) {
            activeReplPanel.webview.postMessage({
                command: 'eval',
                code: code
            });
        }
        else {
            vscode.window.showWarningMessage("REPL Консоль не открыта!");
        }
    });
    context.subscriptions.push(sendToReplDisposable);
    // Регистрируем команду, которую игрок сможет вызвать из палитры (Ctrl+Shift+P)
    let disposable = vscode.commands.registerCommand('freq-wars-console.openRepl', () => {
        const panel = vscode.window.createWebviewPanel('gameRepl', 'REPL Консоль', vscode.ViewColumn.Beside, {
            enableScripts: true,
            retainContextWhenHidden: true // Чтобы редактор не перезагружался при переключении вкладок
        });
        activeReplPanel = panel;
        panel.onDidDispose(() => {
            if (activeReplPanel === panel) {
                activeReplPanel = null;
            }
        });
        panel.webview.onDidReceiveMessage(async (message) => {
            if (message.command === 'log') {
                debugChannel.appendLine(`[Webview Log] ${message.text}`);
            }
            else if (message.command === 'goToDefinition') {
                const className = message.className;
                const capitalized = className.charAt(0).toUpperCase() + className.slice(1);
                debugChannel.appendLine(`[GoToDefinition] Word: "${className}", Capitalized: "${capitalized}"`);
                // 1. Попробуем найти физический файл на диске
                let foundPath = null;
                if (vscode.workspace.workspaceFolders && vscode.workspace.workspaceFolders.length > 0) {
                    for (const folder of vscode.workspace.workspaceFolders) {
                        const wsPath = folder.uri.fsPath;
                        const projectRoot = path.dirname(wsPath);
                        // Сначала ищем в самом воркспейсе
                        foundPath = findFileRecursive(wsPath, `${className}.java`) ||
                            findFileRecursive(wsPath, `${capitalized}.java`);
                        if (foundPath)
                            break;
                        // Если не нашли, ищем в родительской директории (весь проект игры)
                        foundPath = findFileRecursive(projectRoot, `${className}.java`) ||
                            findFileRecursive(projectRoot, `${capitalized}.java`);
                        if (foundPath)
                            break;
                    }
                }
                if (foundPath) {
                    debugChannel.appendLine(`[GoToDefinition] Found physical file: ${foundPath}`);
                    const doc = await vscode.workspace.openTextDocument(vscode.Uri.file(foundPath));
                    await vscode.window.showTextDocument(doc, vscode.ViewColumn.One);
                    return;
                }
                debugChannel.appendLine(`[GoToDefinition] Physical file not found on disk. Falling back to symbols query...`);
                // 2. Если файл не найден, ищем в библиотеках (.jar) через Workspace Symbol Provider
                try {
                    debugChannel.appendLine(`[GoToDefinition] Querying executeWorkspaceSymbolProvider...`);
                    const symbols = await vscode.commands.executeCommand('vscode.executeWorkspaceSymbolProvider', className) || [];
                    debugChannel.appendLine(`[GoToDefinition] Found ${symbols.length} symbols total.`);
                    if (symbols.length > 0) {
                        debugChannel.appendLine(`[GoToDefinition] First 10 symbols:`);
                        symbols.slice(0, 10).forEach(sym => {
                            debugChannel.appendLine(` - name: "${sym.name}", kind: ${sym.kind}, container: "${sym.containerName}"`);
                        });
                    }
                    // Ищем совпадение имени класса/интерфейса (точное или в конце fully qualified name)
                    const classSymbol = symbols.find(sym => {
                        const name = sym.name;
                        const matchesName = name === className ||
                            name === capitalized ||
                            name.endsWith('.' + className) ||
                            name.endsWith('.' + capitalized);
                        return matchesName && (sym.kind === vscode.SymbolKind.Class || sym.kind === vscode.SymbolKind.Interface);
                    });
                    if (classSymbol && classSymbol.location) {
                        debugChannel.appendLine(`[GoToDefinition] Found matching symbol: "${classSymbol.name}", location: ${classSymbol.location.uri.toString()}`);
                        const doc = await vscode.workspace.openTextDocument(classSymbol.location.uri);
                        await vscode.window.showTextDocument(doc, vscode.ViewColumn.One);
                    }
                    else {
                        debugChannel.appendLine(`[GoToDefinition] No matching class/interface symbol found for: ${className}`);
                    }
                }
                catch (err) {
                    debugChannel.appendLine(`[GoToDefinition] Error: ${err.message || err}`);
                }
            }
        }, undefined, context.subscriptions);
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
    <meta http-equiv="Content-Security-Policy" content="default-src 'none'; style-src 'unsafe-inline' https://unpkg.com; font-src https://unpkg.com; script-src 'unsafe-inline' 'unsafe-eval' https://unpkg.com; connect-src ws://localhost:8080 http://localhost:8080; worker-src blob: data:;">
    <link rel="stylesheet" href="https://unpkg.com/monaco-editor@0.45.0/min/vs/editor/editor.main.css">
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
        const vscode = acquireVsCodeApi();

        window.onerror = function (message, source, lineno, colno, error) {
            vscode.postMessage({
                command: 'log',
                text: '[Webview Error]: ' + message + ' at ' + source + ':' + lineno + ':' + colno
            });
        };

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
        window.MonacoEnvironment = {
            getWorkerUrl: function(workerId, label) {
                return 'data:text/javascript;charset=utf-8,' + encodeURIComponent(
                    'self.MonacoEnvironment = { baseUrl: "https://unpkg.com/monaco-editor@0.45.0/min/" };' +
                    'importScripts("https://unpkg.com/monaco-editor@0.45.0/min/vs/base/worker/workerMain.js");'
                );
            }
        };

        require.config({
            paths: { 'vs': 'https://unpkg.com/monaco-editor@0.45.0/min/vs' },
            onError: function (err) {
                vscode.postMessage({
                    command: 'log',
                    text: '[RequireJS Error]: ' + err.message
                });
            }
        });

        require(['vs/editor/editor.main', 'vs/basic-languages/java/java'], function () {
            // Получаем цвета темы из VS Code CSS-переменных
            const getThemeColor = (varName) => getComputedStyle(document.body).getPropertyValue(varName).trim();
            const isLightTheme = document.body.classList.contains('vscode-light');
            const baseTheme = isLightTheme ? 'vs' : 'vs-dark';

            const methodColor = isLightTheme ? '795E26' : 'DCDCAA';
            const typeColor = isLightTheme ? '267F99' : '4EC9B0';

            monaco.editor.defineTheme('vscode-match', {
                base: baseTheme,
                inherit: true,
                rules: [
                    { token: 'entity.name.function', foreground: methodColor },
                    { token: 'type.identifier', foreground: typeColor }
                ],
                colors: {
                    'editor.background': getThemeColor('--vscode-editor-background') || (isLightTheme ? '#ffffff' : '#1e1e1e'),
                    'editor.foreground': getThemeColor('--vscode-editor-foreground') || (isLightTheme ? '#000000' : '#bbbbbb')
                }
            });

            // Кастомный Monarch токенизатор для Java, чтобы раскрашивать классы и методы на клиенте
            monaco.languages.setMonarchTokensProvider('java', {
                keywords: [
                    'abstract', 'continue', 'for', 'new', 'switch', 'assert', 'default',
                    'goto', 'package', 'synchronized', 'boolean', 'do', 'if', 'private',
                    'this', 'break', 'double', 'implements', 'protected', 'throw',
                    'byte', 'else', 'import', 'public', 'throws', 'case', 'enum',
                    'instanceof', 'return', 'transient', 'catch', 'extends', 'int',
                    'short', 'try', 'char', 'final', 'interface', 'static', 'void',
                    'class', 'finally', 'long', 'strictfp', 'volatile', 'const',
                    'float', 'native', 'super', 'while', 'record', 'var', 'non-sealed',
                    'permits', 'sealed', 'yield', 'true', 'false', 'null'
                ],
                operators: [
                    '=', '>', '<', '!', '~', '?', ':',
                    '==', '<=', '>=', '!=', '&&', '||', '++', '--',
                    '+', '-', '*', '/', '&', '|', '^', '%', '<<',
                    '>>', '>>>', '+=', '-=', '*=', '/=', '&=', '|=',
                    '^=', '%=', '<<=', '>>=', '>>>='
                ],
                symbols:  /[=><!~?:&|+\\-*\\/\\^%]+/,
                escapes: /\\\\(?:[abfnrtv\\\\\\"']|x[0-9A-Fa-f]{1,4}|u[0-9A-Fa-f]{4}|U[0-9A-Fa-f]{8})/,
                tokenizer: {
                    root: [
                        [/[a-zA-Z_][a-zA-Z0-9_]*(?=\\()/, 'entity.name.function'],
                        [/[A-Z][a-zA-Z0-9_]*/, 'type.identifier'],
                        [/[a-z_][a-zA-Z0-9_]*/, {
                            cases: {
                                '@keywords': 'keyword',
                                '@default': 'identifier'
                            }
                        }],
                        { include: '@whitespace' },
                        [/[{}()\\[\\]]/, '@brackets'],
                        [/[<>](?!@symbols)/, '@brackets'],
                        [/@symbols/, {
                            cases: {
                                '@operators': 'operator',
                                '@default': ''
                            }
                        }],
                        [/\\d*\\.\\d+([eE][\\-+]?\\d+)?([fFdD])?/, 'number.float'],
                        [/0[xX][0-9a-fA-F]+[lL]?/, 'number.hex'],
                        [/\\d+[lL]?/, 'number'],
                        [/[;,.]/, 'delimiter'],
                        [/"([^"\\\\]|\\\\.)*$/, 'string.invalid'],
                        [/"/, 'string', '@string'],
                        [/'[^\\\\']'/, 'string'],
                        [/'/, 'string.invalid'],
                        [/'/, 'string', '@character']
                    ],
                    whitespace: [
                        [/[ \\t\\r\\n]+/, 'white'],
                        [/\\/\\*/, 'comment', '@comment'],
                        [/\\/\\/.*$/, 'comment']
                    ],
                    comment: [
                        [/[^\\/*]+/, 'comment'],
                        [/\\/\\*/, 'comment', '@push'],
                        [/\\*\\//, 'comment', '@pop'],
                        [/[\\/*]/, 'comment']
                    ],
                    string: [
                        [/[^\\\\"]+/, 'string'],
                        [/@escapes/, 'string.escape'],
                        [/\\\\./, 'string.escape.invalid'],
                        [/"/, 'string', '@pop']
                    ],
                    character: [
                        [/[^\\\\']+/, 'string'],
                        [/@escapes/, 'string.escape'],
                        [/\\\\./, 'string.escape.invalid'],
                        [/'/, 'string', '@pop']
                    ]
                }
            });
            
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

            // Регистрируем Hover (подсказка аргументов и документации)
            monaco.languages.registerHoverProvider('java', {
                provideHover: async (model, position) => {
                    const code = model.getValue();
                    try {
                        const res = await fetch('http://localhost:8080/hover', {
                            method: 'POST',
                            headers: { 'Content-Type': 'application/json' },
                            body: JSON.stringify({ code, position })
                        });
                        if (res.ok) {
                            const data = await res.json();
                            if (data && data.length > 0) {
                                const contents = data.map(item => {
                                    let val = '\u0060\u0060\u0060java\\n' + item.signature + '\\n\u0060\u0060\u0060';
                                    if (item.doc) {
                                        val += '\\n\\n' + item.doc;
                                    }
                                    return { value: val };
                                });
                                return { contents: contents };
                            }
                        }
                    } catch (err) {
                        console.error("Нет связи для подсказки сигнатур", err);
                    }
                    return null;
                }
            });

            // Регистрируем подсказку сигнатур при вводе аргументов
            monaco.languages.registerSignatureHelpProvider('java', {
                signatureHelpTriggerCharacters: ['(', ','],
                provideSignatureHelp: async (model, position, token, context) => {
                    const code = model.getValue();
                    try {
                        const res = await fetch('http://localhost:8080/hover', {
                            method: 'POST',
                            headers: { 'Content-Type': 'application/json' },
                            body: JSON.stringify({ code, position })
                        });
                        if (res.ok) {
                            const data = await res.json();
                            if (data && data.length > 0) {
                                const signatures = data.map(item => {
                                    const sig = item.signature;
                                    const params = [];
                                    const start = sig.indexOf('(');
                                    const end = sig.lastIndexOf(')');
                                    if (start !== -1 && end !== -1) {
                                        const paramStr = sig.substring(start + 1, end);
                                        if (paramStr.trim()) {
                                            const parts = paramStr.split(',');
                                            parts.forEach(p => {
                                                params.push({ label: p.trim() });
                                            });
                                        }
                                    }
                                    return {
                                        label: sig,
                                        documentation: item.doc || '',
                                        parameters: params
                                    };
                                });

                                const textUntilPosition = model.getValueInRange({
                                    startLineNumber: 1,
                                    startColumn: 1,
                                    endLineNumber: position.lineNumber,
                                    endColumn: position.column
                                });
                                
                                let activeParam = 0;
                                const lastOpenParen = textUntilPosition.lastIndexOf('(');
                                if (lastOpenParen !== -1) {
                                    const afterParen = textUntilPosition.substring(lastOpenParen);
                                    activeParam = (afterParen.match(/,/g) || []).length;
                                }

                                return {
                                    value: {
                                        activeParameter: activeParam,
                                        activeSignature: 0,
                                        signatures: signatures
                                    },
                                    dispose: () => {}
                                };
                            }
                        }
                    } catch (err) {
                        console.error("Ошибка подсказки сигнатур при вводе", err);
                    }
                    return null;
                }
            });

            // Регистрируем Go to Definition (переход по классам)
            monaco.languages.registerDefinitionProvider('java', {
                provideDefinition: async (model, position) => {
                    const word = model.getWordAtPosition(position);
                    if (word) {
                        return {
                            uri: model.uri,
                            range: new monaco.Range(position.lineNumber, position.column, position.lineNumber, position.column)
                        };
                    }
                    return null;
                }
            });

            // Создаем сам редактор
            window.editor = monaco.editor.create(document.getElementById('editor-container'), {
                value: '// factory.spawn();',
                language: 'java',
                theme: 'vscode-match', // Динамически подстраиваем под тему VS Code
                minimap: { enabled: false },
                automaticLayout: true,
                fontSize: 13,
                scrollBeyondLastLine: false
            });

            async function triggerGoToDefinition(position) {
                const model = window.editor.getModel();
                const word = model.getWordAtPosition(position);
                if (!word) return;
                
                let targetClass = word.word;
                
                // Строим срез кода, заканчивающийся на "слово(", чтобы заставить JShell вернуть сигнатуру метода
                const textUntilWordEnd = model.getValueInRange({
                    startLineNumber: 1,
                    startColumn: 1,
                    endLineNumber: position.lineNumber,
                    endColumn: word.endColumn
                });
                const modifiedCode = textUntilWordEnd + '(';
                
                const queryPosition = {
                    lineNumber: position.lineNumber,
                    column: word.endColumn + 1
                };
                
                // Пробуем получить сигнатуру через эндпоинт подсказок, чтобы вытащить имя класса функции
                try {
                    const res = await fetch('http://localhost:8080/hover', {
                        method: 'POST',
                        headers: { 'Content-Type': 'application/json' },
                        body: JSON.stringify({ code: modifiedCode, position: queryPosition })
                    });
                    if (res.ok) {
                        const data = await res.json();
                        if (data && data.length > 0) {
                            const sig = data[0].signature;
                            const parenIdx = sig.indexOf('(');
                            if (parenIdx !== -1) {
                                let beforeParen = sig.substring(0, parenIdx).trim();
                                // Удаляем генерики <...>, так как пробелы внутри них ломают логику split
                                beforeParen = beforeParen.replace(/<[^>]+>/g, '');
                                const spaceParts = beforeParen.split(/\\s+/);
                                const methodPath = spaceParts[spaceParts.length - 1];
                                const dotParts = methodPath.split('.');
                                if (dotParts.length >= 2) {
                                    targetClass = dotParts[dotParts.length - 2];
                                } else {
                                    targetClass = dotParts[0];
                                }
                            }
                        }
                    }
                } catch (err) {
                    console.error("Ошибка при определении класса функции:", err);
                }
                
                vscode.postMessage({
                    command: 'goToDefinition',
                    className: targetClass
                });
            }

            // Обрабатываем Ctrl+Click
            window.editor.onMouseUp((e) => {
                if (e.event.leftButton && (e.event.ctrlKey || e.event.metaKey)) {
                    const position = e.target.position;
                    if (position) {
                        triggerGoToDefinition(position);
                    }
                }
            });

            // Обрабатываем клавишу F12
            window.editor.addCommand(monaco.KeyCode.F12, function() {
                const position = window.editor.getPosition();
                if (position) {
                    triggerGoToDefinition(position);
                }
            });

            // Назначаем горячую клавишу Ctrl+Enter (или Cmd+Enter) на отправку
            window.editor.addCommand(monaco.KeyMod.CtrlCmd | monaco.KeyCode.Enter, function() {
                sendCode();
            });
        });

        // 3. Логика отправки кода
        function sendCode(customCode) {
            const code = (typeof customCode === 'string') ? customCode : (window.editor ? window.editor.getValue() : '');
            if (code.trim() !== '' && ws.readyState === WebSocket.OPEN) {
                output.textContent += '\\n[Выполняю]:\\n' + code;
                output.scrollTop = output.scrollHeight;
                ws.send(code);
                if (typeof customCode !== 'string' && window.editor) {
                    window.editor.setValue(''); // Очищаем редактор после отправки
                }
            }
        }

        sendBtn.addEventListener('click', sendCode);

        // Слушаем сообщения от Extension Host (например, запуск кода из нативного редактора)
        window.addEventListener('message', event => {
            const message = event.data;
            if (message.command === 'eval') {
                sendCode(message.code);
            }
        });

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

/***/ }),
/* 2 */
/***/ ((module) => {

module.exports = require("fs");

/***/ }),
/* 3 */
/***/ ((module) => {

module.exports = require("path");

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