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
const BUILD_NUMBER = "20261226-003345.473";
const debugChannel = vscode.window.createOutputChannel("Freq Wars Debug");
const classNameDefaults = {
    structure: 'MyStructure',
    packetHandler: 'MyPacketHandler',
    targetSelector: 'MyTargetSelector',
    routingPredicate: 'MyRoutingPredicate'
};
const classTemplates = {
    structure: `import com.mixfa.freq_wars.api.core.Behavior;
import com.mixfa.freq_wars.api.model.NetworkPacket;
import com.mixfa.freq_wars.api.network.PacketReceivedResult;
import com.mixfa.freq_wars.api.network.StructureControl;

public class __CLASS_NAME__ implements Behavior {
    @Override
    public PacketReceivedResult onPacketReceived(StructureControl structureControl, NetworkPacket packet, StructureControl source, long flags) {
        return PacketReceivedResult.SKIPPED;
    }
}`,
    packetHandler: `import com.mixfa.freq_wars.api.model.NetworkPacket;
import com.mixfa.freq_wars.api.network.PacketHandler;
import com.mixfa.freq_wars.api.network.PacketReceivedResult;
import com.mixfa.freq_wars.api.network.StructureControl;

public class __CLASS_NAME__ implements PacketHandler {
    @Override
    public PacketReceivedResult onPacketReceived(StructureControl structureControl, NetworkPacket packet, StructureControl source, long flags) {
        return PacketReceivedResult.SKIPPED;
    }
}`,
    targetSelector: `import com.mixfa.freq_wars.api.model.NetworkPacket;
import com.mixfa.freq_wars.api.network.RoutingTargetSelector;
import com.mixfa.freq_wars.api.network.StructureControl;

public class __CLASS_NAME__ implements RoutingTargetSelector {
    @Override
    public boolean test(StructureControl source, StructureControl target, NetworkPacket packet) {
        return true;
    }
}`,
    routingPredicate: `import com.mixfa.freq_wars.api.enumeration.RoutingType;
import com.mixfa.freq_wars.api.model.NetworkPacket;
import com.mixfa.freq_wars.api.model.PacketRoutingPredicate;
import com.mixfa.freq_wars.api.network.StructureControl;

public class __CLASS_NAME__ implements PacketRoutingPredicate {
    @Override
    public RoutingType shouldRoute(NetworkPacket packet, StructureControl currentStruct) {
        return RoutingType.ROUTE;
    }
}`
};
const gameApiCompletions = [
    { label: 'canPlaceStructure', detail: 'boolean canPlaceStructure(int x, int y)', insertText: 'canPlaceStructure(\u0024{1:x}, \u0024{2:y})', documentation: 'Checks terrain and occupancy at a tile, excluding costs and type-specific requirements.' },
    { label: 'deployStructure', detail: '<T extends Structure> T deployStructure(int x, int y, SimpleStructure<T> creator)', insertText: 'deployStructure(\u0024{1:x}, \u0024{2:y}, \u0024{3:MyStructure::new})', documentation: 'Deploys a structure at the given tile.' },
    { label: 'deployMiner', detail: '<T extends Structure> T deployMiner(int x, int y, SimpleStructure<T> creator)', insertText: 'deployMiner(\u0024{1:x}, \u0024{2:y}, \u0024{3:MyMiner::new})', documentation: 'Deploys a miner at the given tile.' },
    { label: 'deployProcessor', detail: '<T extends Structure> T deployProcessor(int x, int y, Processor<T> creator)', insertText: 'deployProcessor(\u0024{1:x}, \u0024{2:y}, \u0024{3:MyProcessor::new})', documentation: 'Deploys a processor at the given tile.' },
    { label: 'deployTransmitter', detail: '<T extends Structure> T deployTransmitter(int x, int y, SimpleStructure<T> creator)', insertText: 'deployTransmitter(\u0024{1:x}, \u0024{2:y}, \u0024{3:MyTransmitter::new})', documentation: 'Deploys a transmitter at the given tile.' },
    { label: 'deployRadar', detail: '<T extends Structure> T deployRadar(int x, int y, Radar<T> creator)', insertText: 'deployRadar(\u0024{1:x}, \u0024{2:y}, \u0024{3:MyRadar::new})', documentation: 'Deploys a radar at the given tile.' },
    { label: 'deployJammer', detail: '<T extends Structure> T deployJammer(int x, int y, Jammer<T> creator)', insertText: 'deployJammer(\u0024{1:x}, \u0024{2:y}, \u0024{3:MyJammer::new})', documentation: 'Deploys a jammer at the given tile.' },
    { label: 'registerCreator', detail: 'Register a structure behavior class as a build option', insertText: 'registerCreator(\u0024{1:"Structure name"}, \u0024{2:MyStructure.class})', documentation: 'The class must implement Behavior and have a no-argument or StructureControl constructor.' },
    { label: 'registerPacketHandler', detail: 'Register a packet handler class', insertText: 'registerPacketHandler(\u0024{1:"Handler name"}, \u0024{2:MyPacketHandler.class})', documentation: 'The class must implement PacketHandler and have a no-argument or StructureControl constructor.' },
    { label: 'registerRoutingTargetSelector', detail: 'Register a network target selector class', insertText: 'registerRoutingTargetSelector(\u0024{1:"Selector name"}, \u0024{2:MyTargetSelector.class})', documentation: 'The class must implement RoutingTargetSelector.' },
    { label: 'registerPacketRoutingPredicate', detail: 'Register a packet routing predicate class', insertText: 'registerPacketRoutingPredicate(\u0024{1:"Predicate name"}, \u0024{2:MyRoutingPredicate.class})', documentation: 'The class must implement PacketRoutingPredicate.' },
    { label: 'upgradeStructure', detail: 'void upgradeStructure(int x, int y)', insertText: 'upgradeStructure(\u0024{1:x}, \u0024{2:y})', documentation: 'Upgrades the structure at the given tile.' },
    { label: 'removeStructure', detail: 'void removeStructure(int x, int y)', insertText: 'removeStructure(\u0024{1:x}, \u0024{2:y})', documentation: 'Removes the structure at the given tile.' }
];
const gameApiTypes = [
    { label: 'Behavior', detail: 'Structure behavior and packet handler base interface' },
    { label: 'PacketHandler', detail: 'Receives network packets' },
    { label: 'RoutingTargetSelector', detail: 'Selects reachable packet destinations' },
    { label: 'PacketRoutingPredicate', detail: 'Chooses how a packet is routed' },
    { label: 'StructureControl', detail: 'Control and state for a structure' },
    { label: 'NetworkPacket', detail: 'Packet passed through the network' },
    { label: 'PacketReceivedResult', detail: 'PROCESSED or SKIPPED' },
    { label: 'RoutingType', detail: 'ROUTE, DO_NOT_ROUTE, or SKIP' },
    { label: 'StructureType', detail: 'Built-in structure category' }
];
const javaSnippetCompletions = [
    { label: 'sout', detail: 'Print a value', insertText: 'System.out.println(\u0024{1:value});' },
    { label: 'fori', detail: 'Indexed for loop', insertText: 'for (int \u0024{1:i} = 0; \u0024{1:i} < \u0024{2:count}; \u0024{1:i}++) {\n\t$0\n}' },
    { label: 'ifnull', detail: 'Null check', insertText: 'if (\u0024{1:value} == null) {\n\t$0\n}' },
    { label: 'trycatch', detail: 'Try/catch block', insertText: 'try {\n\t$0\n} catch (Exception \u0024{1:error}) {\n\t\u0024{2:error}.printStackTrace();\n}' }
];
const classTemplateLabels = {
    structure: { label: 'Freq Wars: Structure behavior class', detail: 'Full class template; registers as a build option', filterText: 'fw structure behavior class' },
    packetHandler: { label: 'Freq Wars: Packet handler class', detail: 'Full class template for PacketHandler', filterText: 'fw packet handler class' },
    targetSelector: { label: 'Freq Wars: Network target selector class', detail: 'Full class template for RoutingTargetSelector', filterText: 'fw target selector class' },
    routingPredicate: { label: 'Freq Wars: Packet routing predicate class', detail: 'Full class template for PacketRoutingPredicate', filterText: 'fw routing predicate class' }
};
const parameterMemberCompletions = {
    StructureControl: [
        { label: 'id', detail: 'int id()', insertText: 'id()' },
        { label: 'x', detail: 'int x()', insertText: 'x()' },
        { label: 'y', detail: 'int y()', insertText: 'y()' },
        { label: 'name', detail: 'String name()', insertText: 'name()' },
        { label: 'structureType', detail: 'StructureType structureType()', insertText: 'structureType()' },
        { label: 'structureLevel', detail: 'NetworkStructureLevel structureLevel()', insertText: 'structureLevel()' },
        { label: 'resources', detail: 'Map<ResourceType, Long> resources()', insertText: 'resources()' },
        { label: 'freeInventorySpace', detail: 'long freeInventorySpace()', insertText: 'freeInventorySpace()' },
        { label: 'obtainToken', detail: 'ResourceToken obtainToken(ResourceType type, long amount)', insertText: 'obtainToken(\u0024{1:type}, \u0024{2:amount})' },
        { label: 'putToken', detail: 'void putToken(ResourceToken token)', insertText: 'putToken(\u0024{1:token})' },
        { label: 'putTokenIfPossible', detail: 'void putTokenIfPossible(ResourceToken token)', insertText: 'putTokenIfPossible(\u0024{1:token})' },
        { label: 'queueSend', detail: 'void queueSend(StructureControl dst, NetworkPacket packet, long flags)', insertText: 'queueSend(\u0024{1:destination}, \u0024{2:packet}, \u0024{3:flags})' },
        { label: 'trySendToTransmitter', detail: 'boolean trySendToTransmitter(NetworkPacket packet, long flags)', insertText: 'trySendToTransmitter(\u0024{1:packet}, \u0024{2:flags})' },
        { label: 'ports', detail: 'Ports<? extends StructureControl> ports()', insertText: 'ports()' },
        { label: 'data', detail: 'Set<NetworkStructData> data()', insertText: 'data()' },
        { label: 'packetHandlers', detail: 'PacketHandlerWrapper<?>[] packetHandlers()', insertText: 'packetHandlers()' },
        { label: 'addPacketHandler', detail: 'Add a packet handler to this structure', insertText: 'addPacketHandler(\u0024{1:handler})' },
        { label: 'findFirstDataOfClass', detail: 'Find structure data by class', insertText: 'findFirstDataOfClass(\u0024{1:DataType.class})' },
        { label: 'isHealthy', detail: 'boolean isHealthy()', insertText: 'isHealthy()' },
        { label: 'isEnabled', detail: 'boolean isEnabled()', insertText: 'isEnabled()' },
        { label: 'isCloudStorage', detail: 'boolean isCloudStorage()', insertText: 'isCloudStorage()' }
    ],
    String: [
        { label: 'length', detail: 'int length()', insertText: 'length()' },
        { label: 'isEmpty', detail: 'boolean isEmpty()', insertText: 'isEmpty()' },
        { label: 'contains', detail: 'boolean contains(CharSequence value)', insertText: 'contains(\u0024{1:value})' },
        { label: 'startsWith', detail: 'boolean startsWith(String prefix)', insertText: 'startsWith(\u0024{1:prefix})' },
        { label: 'substring', detail: 'String substring(int beginIndex)', insertText: 'substring(\u0024{1:beginIndex})' },
        { label: 'toLowerCase', detail: 'String toLowerCase()', insertText: 'toLowerCase()' },
        { label: 'toUpperCase', detail: 'String toUpperCase()', insertText: 'toUpperCase()' }
    ],
    PacketReceivedResult: [
        { label: 'PROCESSED', detail: 'PacketReceivedResult.PROCESSED', insertText: 'PROCESSED', kind: 'EnumMember' },
        { label: 'SKIPPED', detail: 'PacketReceivedResult.SKIPPED', insertText: 'SKIPPED', kind: 'EnumMember' }
    ],
    RoutingType: [
        { label: 'ROUTE', detail: 'Route this packet to matching destinations', insertText: 'ROUTE', kind: 'EnumMember' },
        { label: 'DO_NOT_ROUTE', detail: 'Do not route this packet', insertText: 'DO_NOT_ROUTE', kind: 'EnumMember' },
        { label: 'SKIP', detail: 'Skip this routing predicate', insertText: 'SKIP', kind: 'EnumMember' }
    ],
    NetworkPacket: [
        { label: 'toString', detail: 'String toString()', insertText: 'toString()' },
        { label: 'hashCode', detail: 'int hashCode()', insertText: 'hashCode()' },
        { label: 'equals', detail: 'boolean equals(Object other)', insertText: 'equals(\u0024{1:other})' },
        { label: 'getClass', detail: 'Class<?> getClass()', insertText: 'getClass()' }
    ]
};
function getMethodParameters(source, cursorOffset) {
    const text = source.slice(0, cursorOffset);
    const methodHeader = /(?:(?:public|protected|private|static|final|synchronized|abstract|default|native|strictfp)\s+)*(?:[\w$.,?]+(?:<[^{};()]*>)?(?:\[\])?\s+)+([A-Za-z_$][\w$]*)\s*\(([^()]*)\)\s*(?:throws\s+[\w$.,\s]+)?\s*\{/g;
    let activeParameters = [];
    let match;
    const openBraceBalance = (body) => {
        let balance = 0;
        let quote = '';
        let escaped = false;
        let lineComment = false;
        let blockComment = false;
        for (let index = 0; index < body.length; index++) {
            const current = body[index];
            const next = body[index + 1];
            if (lineComment) {
                if (current === '\n') {
                    lineComment = false;
                }
                continue;
            }
            if (blockComment) {
                if (current === '*' && next === '/') {
                    blockComment = false;
                    index++;
                }
                continue;
            }
            if (quote) {
                if (escaped) {
                    escaped = false;
                }
                else if (current === '\\') {
                    escaped = true;
                }
                else if (current === quote) {
                    quote = '';
                }
                continue;
            }
            if (current === '/' && next === '/') {
                lineComment = true;
                index++;
            }
            else if (current === '/' && next === '*') {
                blockComment = true;
                index++;
            }
            else if (current === '"' || current === "'") {
                quote = current;
            }
            else if (current === '{') {
                balance++;
            }
            else if (current === '}') {
                balance--;
            }
        }
        return balance;
    };
    const parseParameters = (parameters) => {
        const parts = [];
        let genericDepth = 0;
        let partStart = 0;
        for (let index = 0; index < parameters.length; index++) {
            if (parameters[index] === '<') {
                genericDepth++;
            }
            if (parameters[index] === '>') {
                genericDepth = Math.max(0, genericDepth - 1);
            }
            if (parameters[index] === ',' && genericDepth === 0) {
                parts.push(parameters.slice(partStart, index));
                partStart = index + 1;
            }
        }
        parts.push(parameters.slice(partStart));
        return parts.flatMap(rawParameter => {
            const cleaned = rawParameter
                .replace(/@[A-Za-z_$][\w$.]*(?:\([^)]*\))?\s*/g, '')
                .replace(/\bfinal\s+/g, '')
                .trim();
            const nameMatch = /([A-Za-z_$][\w$]*)\s*(\[\s*\])?$/.exec(cleaned);
            if (!nameMatch) {
                return [];
            }
            const arraySuffix = nameMatch[2] ? '[]' : '';
            const type = (cleaned.slice(0, nameMatch.index).trim() + arraySuffix).trim();
            return type ? [{ name: nameMatch[1], type }] : [];
        });
    };
    while ((match = methodHeader.exec(text)) !== null) {
        const bodyStart = match.index + match[0].lastIndexOf('{');
        if (openBraceBalance(text.slice(bodyStart)) > 0) {
            activeParameters = parseParameters(match[2]);
        }
    }
    return activeParameters;
}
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
                if (res) {
                    return res;
                }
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
function getCompleteStatement(document, activeLineNum) {
    let startLine = activeLineNum;
    let endLine = activeLineNum;
    const getBalance = (start, end) => {
        let balance = 0;
        let inString = false;
        let escape = false;
        for (let l = start; l <= end; l++) {
            const text = document.lineAt(l).text;
            for (let i = 0; i < text.length; i++) {
                const char = text[i];
                if (escape) {
                    escape = false;
                    continue;
                }
                if (char === '\\') {
                    escape = true;
                    continue;
                }
                if (char === '"') {
                    inString = !inString;
                    continue;
                }
                if (inString) {
                    continue;
                }
                if (char === '(' || char === '{' || char === '[') {
                    balance++;
                }
                else if (char === ')' || char === '}' || char === ']') {
                    balance--;
                }
            }
        }
        return balance;
    };
    while (startLine > 0) {
        const balanceBefore = getBalance(startLine, activeLineNum);
        if (balanceBefore < 0) {
            startLine--;
        }
        else {
            const prevLineText = document.lineAt(startLine - 1).text.trim();
            if (prevLineText.endsWith(';') || prevLineText.endsWith('{') || prevLineText.endsWith('}')) {
                break;
            }
            const currentLineText = document.lineAt(startLine).text.trim();
            if (currentLineText.startsWith('var ') || currentLineText.startsWith('int ') ||
                currentLineText.startsWith('double ') || currentLineText.startsWith('String ') ||
                currentLineText.startsWith('public ') || currentLineText.startsWith('private ') ||
                currentLineText.startsWith('class ') || currentLineText.startsWith('import ')) {
                break;
            }
            startLine--;
        }
    }
    while (endLine < document.lineCount - 1) {
        const balance = getBalance(startLine, endLine);
        const currentLineText = document.lineAt(endLine).text.trim();
        if (balance <= 0 && (currentLineText.endsWith(';') || currentLineText.endsWith('{') || currentLineText.endsWith('}'))) {
            break;
        }
        endLine++;
    }
    let codeLines = [];
    for (let l = startLine; l <= endLine; l++) {
        codeLines.push(document.lineAt(l).text);
    }
    return codeLines.join('\n');
}
function activate(context) {
    let activeReplPanel = null;
    const javaCompletionProvider = vscode.languages.registerCompletionItemProvider({ language: 'java' }, {
        provideCompletionItems(document, position) {
            const linePrefix = document.lineAt(position.line).text.slice(0, position.character);
            const wordRange = document.getWordRangeAtPosition(position) ||
                new vscode.Range(position, position);
            const items = [];
            const isGameMember = /(?:^|[^\w$])game\.[\w$]*$/.test(linePrefix);
            const methodParameters = getMethodParameters(document.getText(), document.offsetAt(position));
            const memberAccess = /([A-Za-z_$][\w$]*)\.([A-Za-z_$]*)$/.exec(linePrefix);
            const accessedParameter = memberAccess
                ? methodParameters.find(parameter => parameter.name === memberAccess[1])
                : undefined;
            if (isGameMember) {
                for (const definition of gameApiCompletions) {
                    const item = new vscode.CompletionItem(definition.label, vscode.CompletionItemKind.Method);
                    item.detail = definition.detail;
                    item.documentation = new vscode.MarkdownString(definition.documentation);
                    item.insertText = new vscode.SnippetString(definition.insertText);
                    item.range = wordRange;
                    item.sortText = '00-' + definition.label;
                    items.push(item);
                }
            }
            if (accessedParameter) {
                const typeName = accessedParameter.type
                    .replace(/<.*>/, '')
                    .replace(/\[\]/g, '')
                    .split('.')
                    .pop() || '';
                for (const definition of parameterMemberCompletions[typeName] || []) {
                    const kind = definition.kind === 'EnumMember'
                        ? vscode.CompletionItemKind.EnumMember
                        : vscode.CompletionItemKind.Method;
                    const item = new vscode.CompletionItem(definition.label, kind);
                    item.detail = definition.detail;
                    item.insertText = new vscode.SnippetString(definition.insertText);
                    item.range = wordRange;
                    item.sortText = '00-' + definition.label;
                    items.push(item);
                }
            }
            else if (!isGameMember) {
                for (const parameter of methodParameters) {
                    const item = new vscode.CompletionItem(parameter.name, vscode.CompletionItemKind.Variable);
                    item.detail = 'Method parameter · ' + parameter.type;
                    item.insertText = parameter.name;
                    item.range = wordRange;
                    item.sortText = '00-parameter-' + parameter.name;
                    items.push(item);
                }
                for (const type of gameApiTypes) {
                    const item = new vscode.CompletionItem(type.label, vscode.CompletionItemKind.Interface);
                    item.detail = type.detail;
                    item.range = wordRange;
                    item.sortText = '10-' + type.label;
                    items.push(item);
                }
                for (const snippet of javaSnippetCompletions) {
                    const item = new vscode.CompletionItem(snippet.label, vscode.CompletionItemKind.Snippet);
                    item.detail = snippet.detail;
                    item.insertText = new vscode.SnippetString(snippet.insertText);
                    item.range = wordRange;
                    item.sortText = '20-' + snippet.label;
                    items.push(item);
                }
                for (const [key, template] of Object.entries(classTemplates)) {
                    const label = classTemplateLabels[key];
                    const item = new vscode.CompletionItem(label.label, vscode.CompletionItemKind.Snippet);
                    item.detail = label.detail + ' · type fw';
                    item.filterText = label.filterText;
                    item.insertText = new vscode.SnippetString(template.replace(/__CLASS_NAME__/g, '\u0024{1:' + classNameDefaults[key] + '}') + '\n\n$0');
                    item.range = wordRange;
                    item.sortText = '30-' + label.label;
                    items.push(item);
                }
            }
            return items;
        }
    }, '.', ' ', 'f');
    context.subscriptions.push(javaCompletionProvider);
    const insertClassTemplateCommand = vscode.commands.registerCommand('freq-wars.addTemplate', async () => {
        const targetPanel = activeReplPanel?.active ? activeReplPanel : undefined;
        const choices = Object.entries(classTemplateLabels).map(([key, value]) => ({
            label: value.label,
            description: value.detail,
            key
        }));
        const choice = await vscode.window.showQuickPick(choices, {
            placeHolder: 'Choose the class type to insert'
        });
        if (!choice) {
            return;
        }
        const className = await vscode.window.showInputBox({
            prompt: 'Java class name',
            value: classNameDefaults[choice.key],
            validateInput: value => /^[A-Za-z_$][A-Za-z0-9_$]*$/.test(value.trim())
                ? undefined
                : 'Enter a valid Java class name.'
        });
        if (!className) {
            return;
        }
        if (targetPanel) {
            await targetPanel.webview.postMessage({
                command: 'insertTemplate',
                templateKey: choice.key,
                className: className.trim()
            });
            return;
        }
        const editor = vscode.window.activeTextEditor;
        if (!editor) {
            void vscode.window.showWarningMessage('Open a Java editor or the Freq Wars REPL to insert a class template.');
            return;
        }
        const source = classTemplates[choice.key].replace(/__CLASS_NAME__/g, className.trim());
        await editor.edit(edit => edit.replace(editor.selection, source + '\n\n'));
        editor.revealRange(editor.selection, vscode.TextEditorRevealType.InCenter);
    });
    context.subscriptions.push(insertClassTemplateCommand);
    // Регистрируем команду отправки кода из нативного редактора
    let sendToReplDisposable = vscode.commands.registerCommand('freq-wars.run', () => {
        if (activeReplPanel?.active) {
            void activeReplPanel.webview.postMessage({ command: 'run' });
            return;
        }
        const editor = vscode.window.activeTextEditor;
        if (!editor) {
            vscode.window.showWarningMessage('Open the Freq Wars REPL or a Java editor to run code.');
            return;
        }
        let code = editor.document.getText(editor.selection);
        if (!code) {
            // Если ничего не выделено, извлекаем полную многострочную инструкцию
            code = getCompleteStatement(editor.document, editor.selection.active.line);
        }
        if (code && activeReplPanel) {
            activeReplPanel.webview.postMessage({
                command: 'eval',
                code: code
            });
        }
        else {
            vscode.window.showWarningMessage("Freq Wars REPL is not open.");
        }
    });
    context.subscriptions.push(sendToReplDisposable);
    const registerClassCommand = vscode.commands.registerCommand('freq-wars.registerClass', async () => {
        if (!activeReplPanel) {
            vscode.window.showWarningMessage('Open the Freq Wars REPL before registering a class.');
            return;
        }
        const activeEditor = vscode.window.activeTextEditor;
        if (activeEditor?.document.languageId === 'java') {
            const source = activeEditor.document.getText().replace(/^\s*package\s+([A-Za-z_$][\w$]*(?:\.[A-Za-z_$][\w$]*)*)\s*;/m, (_declaration, packageName) => `import ${packageName}.*;`);
            const className = /\b(?:class|record|enum)\s+([A-Za-z_$][A-Za-z0-9_$]*)\b/.exec(source)?.[1];
            await activeReplPanel.webview.postMessage({ command: 'registerClass', source, className });
            return;
        }
        await activeReplPanel.webview.postMessage({ command: 'registerClass' });
    });
    context.subscriptions.push(registerClassCommand);
    // Регистрируем команду, которую игрок сможет вызвать из палитры (Ctrl+Shift+P)
    let disposable = vscode.commands.registerCommand('freq-wars.openRepl', () => {
        const panel = vscode.window.createWebviewPanel('freq-wars.repl', `Freq Wars REPL · Build ${BUILD_NUMBER}`, vscode.ViewColumn.Beside, {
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
                        if (foundPath) {
                            break;
                        }
                        // Если не нашли, ищем в родительской директории (весь проект игры)
                        foundPath = findFileRecursive(projectRoot, `${className}.java`) ||
                            findFileRecursive(projectRoot, `${capitalized}.java`);
                        if (foundPath) {
                            break;
                        }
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
    <title>Freq Wars REPL</title>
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
        .build-number { color: var(--vscode-descriptionForeground); font-size: 11px; font-family: var(--vscode-editor-font-family); }
        .class-tools { display: flex; flex-wrap: wrap; gap: 6px; align-items: center; margin-top: 8px; }
        .class-tools select, .class-tools input {
            min-height: 28px; padding: 3px 8px; color: var(--vscode-input-foreground);
            background: var(--vscode-input-background); border: 1px solid var(--vscode-input-border);
        }
        .class-tools input { width: 145px; }
        button:disabled { opacity: 0.6; cursor: default; }
    </style>
</head>
<body>
    <div id="header">
        <strong>Вывод игры</strong>
        <span class="build-number">Build ${BUILD_NUMBER}</span>
        <span id="status" style="color:red">Отключено</span>
    </div>
    
 	<div id="output">Ожидание подключения...</div>
    
    <!-- Тот самый ползунок -->
    <div id="resizer"></div>
    
    <!-- Контейнер для Monaco -->
    <div id="editor-container"></div>
    
    <div class="toolbar">
        <span class="hint"><b>Ctrl + Enter</b> run · <b>Ctrl + Space</b> suggestions · type <code>fw</code> for class templates</span>
        <button id="sendBtn">Выполнить (Run)</button>
    </div>

    <div class="class-tools">
        <select id="templateType" aria-label="Class template">
            <option value="structure">Structure behavior</option>
            <option value="packetHandler">Packet handler</option>
            <option value="targetSelector">Network target selector</option>
            <option value="routingPredicate">Network packet routing predicate</option>
        </select>
        <input id="className" type="text" value="MyStructure" aria-label="Class name" spellcheck="false">
        <button id="insertTemplateBtn" type="button" disabled>Insert template</button>
        <select id="registrationType" aria-label="Register class as">
            <option value="auto" selected>Auto detect from class</option>
            <option value="structure">Structure</option>
            <option value="packetHandler">Packet handler</option>
            <option value="targetSelector">Network target selector</option>
            <option value="routingPredicate">Network packet routing predicate</option>
        </select>
        <button id="registerClassBtn" type="button" disabled>Register in game</button>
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
        const templateType = document.getElementById('templateType');
        const registrationType = document.getElementById('registrationType');
        const classNameInput = document.getElementById('className');
        const insertTemplateBtn = document.getElementById('insertTemplateBtn');
        const registerClassBtn = document.getElementById('registerClassBtn');
        const CLASS_TEMPLATES = ${JSON.stringify(classTemplates)};
        const CLASS_NAME_DEFAULTS = ${JSON.stringify(classNameDefaults)};
        const GAME_API_COMPLETIONS = ${JSON.stringify(gameApiCompletions)};
        const GAME_API_TYPES = ${JSON.stringify(gameApiTypes)};
        const JAVA_SNIPPET_COMPLETIONS = ${JSON.stringify(javaSnippetCompletions)};
        const CLASS_TEMPLATE_LABELS = ${JSON.stringify(classTemplateLabels)};
        const PARAMETER_MEMBER_COMPLETIONS = ${JSON.stringify(parameterMemberCompletions)};
        const getMethodParameters = ${getMethodParameters.toString()};
        const pendingPanelActions = [];

        function insertClassTemplate(templateKey, className) {
            if (!/^[A-Za-z_$][A-Za-z0-9_$]*$/.test(className)) {
                output.textContent += '\\nUse a valid Java class name before inserting a template.';
                output.scrollTop = output.scrollHeight;
                return false;
            }

            const template = CLASS_TEMPLATES[templateKey];
            if (!template || !window.editor) return false;

            templateType.value = templateKey;
            classNameInput.value = className;
            registrationType.value = templateKey;
            const source = template.replace(/__CLASS_NAME__/g, className);
            const position = window.editor.getPosition() || { lineNumber: 1, column: 1 };
            const selection = window.editor.getSelection() || new monaco.Range(
                position.lineNumber,
                position.column,
                position.lineNumber,
                position.column
            );
            window.editor.executeEdits('freq-wars-class-template', [{
                range: selection,
                text: source + '\\n\\n',
                forceMoveMarkers: true
            }]);
            window.editor.focus();
            return true;
        }

        // Базовые слова для автокомплита
        const JAVA_KEYWORDS = [
            'public', 'private', 'class', 'interface', 'void', 'int', 'boolean', 'double',
            'if', 'else', 'for', 'while', 'return', 'new', 'var', 'import', 'true', 'false', 'null'
        ];

        // 1. Инициализация WebSocket
        const ws = new WebSocket('ws://localhost:8080/ws');
        ws.onopen = () => {
            status.textContent = 'Connected';
            status.style.color = '#89d185';
            status.title = 'Live game completions are available.';
        };
        ws.onmessage = (event) => {
            output.textContent += '\\n> ' + event.data;
            output.scrollTop = output.scrollHeight;
        };
        ws.onclose = () => {
            status.textContent = 'Offline';
            status.style.color = '#f48771';
            status.title = 'Offline: built-in Java, game API, and class template suggestions still work.';
        };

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
                output.textContent = 'The editor could not load Monaco from unpkg.com. Check your network connection.';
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
                triggerCharacters: ['.', ' ', 'f'],
                provideCompletionItems: async (model, position) => {
                    const code = model.getValue();
                    const wordInfo = model.getWordUntilPosition(position);
                    
                    const textUntilPosition = model.getValueInRange({
                        startLineNumber: position.lineNumber,
                        startColumn: 1,
                        endLineNumber: position.lineNumber,
                        endColumn: wordInfo.startColumn
                    });
                    const lineThroughCursor = model.getValueInRange({
                        startLineNumber: position.lineNumber,
                        startColumn: 1,
                        endLineNumber: position.lineNumber,
                        endColumn: position.column
                    });
                    const isAfterDot = textUntilPosition.trim().endsWith('.');
                    const isGameMember = /(?:^|[^\w$])game\.[\w$]*$/.test(lineThroughCursor);
                    const methodParameters = getMethodParameters(code, model.getOffsetAt(position));
                    const memberAccess = /([A-Za-z_$][\w$]*)\.([A-Za-z_$]*)$/.exec(lineThroughCursor);
                    const accessedParameter = memberAccess
                        ? methodParameters.find(parameter => parameter.name === memberAccess[1])
                        : undefined;
                    const currentWord = wordInfo.word.toLowerCase();
                    const localItems = [];

                    if (!isGameMember && accessedParameter) {
                        const typeName = accessedParameter.type
                            .replace(/<.*>/, '')
                            .replace(/\[\]/g, '')
                            .split('.')
                            .pop();
                        (PARAMETER_MEMBER_COMPLETIONS[typeName] || []).forEach(definition => localItems.push({
                            label: definition.label,
                            kind: definition.kind === 'EnumMember'
                                ? monaco.languages.CompletionItemKind.EnumMember
                                : monaco.languages.CompletionItemKind.Method,
                            detail: definition.detail,
                            insertText: definition.insertText,
                            insertTextRules: monaco.languages.CompletionItemInsertTextRule.InsertAsSnippet,
                            sortText: '00-' + definition.label
                        }));
                    } else if (!isAfterDot && !isGameMember) {
                        methodParameters.forEach(parameter => localItems.push({
                            label: parameter.name,
                            kind: monaco.languages.CompletionItemKind.Variable,
                            detail: 'Method parameter · ' + parameter.type,
                            insertText: parameter.name,
                            sortText: '00-parameter-' + parameter.name
                        }));
                        JAVA_KEYWORDS.forEach(keyword => localItems.push({
                            label: keyword,
                            kind: monaco.languages.CompletionItemKind.Keyword,
                            insertText: keyword,
                            sortText: '40-' + keyword
                        }));
                        GAME_API_TYPES.forEach(type => localItems.push({
                            label: type.label,
                            kind: monaco.languages.CompletionItemKind.Class,
                            detail: type.detail,
                            insertText: type.label,
                            sortText: '20-' + type.label
                        }));
                        JAVA_SNIPPET_COMPLETIONS.forEach(snippet => localItems.push({
                            label: snippet.label,
                            kind: monaco.languages.CompletionItemKind.Snippet,
                            detail: snippet.detail,
                            insertText: snippet.insertText,
                            insertTextRules: monaco.languages.CompletionItemInsertTextRule.InsertAsSnippet,
                            sortText: '10-' + snippet.label
                        }));
                        if (currentWord === '' || currentWord === 'f' || currentWord.startsWith('fw') || currentWord.startsWith('freq')) {
                            Object.keys(CLASS_TEMPLATES).forEach(key => {
                                const templateInfo = CLASS_TEMPLATE_LABELS[key];
                                const template = CLASS_TEMPLATES[key].replace(
                                    /__CLASS_NAME__/g,
                                    '\u0024{1:' + CLASS_NAME_DEFAULTS[key] + '}'
                                );
                                localItems.push({
                                    label: templateInfo.label,
                                    filterText: templateInfo.filterText,
                                    kind: monaco.languages.CompletionItemKind.Snippet,
                                    detail: templateInfo.detail + ' · class name is editable',
                                    insertText: template + '\\n\\n$0',
                                    insertTextRules: monaco.languages.CompletionItemInsertTextRule.InsertAsSnippet,
                                    sortText: '00-' + templateInfo.label
                                });
                            });
                        }
                    }

                    if (isGameMember) {
                        GAME_API_COMPLETIONS.forEach(definition => localItems.push({
                            label: definition.label,
                            kind: monaco.languages.CompletionItemKind.Method,
                            detail: definition.detail,
                            documentation: { value: definition.documentation },
                            insertText: definition.insertText,
                            insertTextRules: monaco.languages.CompletionItemInsertTextRule.InsertAsSnippet,
                            sortText: '00-' + definition.label
                        }));
                    }

                    let remoteItems = [];

                    // Запрашиваем JShell из игры
                    const completionAbort = new AbortController();
                    const completionTimeout = setTimeout(() => completionAbort.abort(), 700);
                    try {
                        const res = await fetch('http://localhost:8080/complete', {
                            method: 'POST',
                            headers: { 'Content-Type': 'application/json' },
                            body: JSON.stringify({ code, position }),
                            signal: completionAbort.signal
                        });
                        if (res.ok) {
                            const data = await res.json();
                            remoteItems = data.map(item => ({
                                label: item.label,
                                kind: monaco.languages.CompletionItemKind[item.kind] || monaco.languages.CompletionItemKind.Property,
                                detail: item.label,
                                insertText: item.insertText,
                                insertTextRules: item.insertText.includes('$')
                                    ? monaco.languages.CompletionItemInsertTextRule.InsertAsSnippet
                                    : monaco.languages.CompletionItemInsertTextRule.None
                            }));
                        }
                    } catch (err) {
                        console.error("Нет связи с игрой для автокомплита", err);
                    } finally {
                        clearTimeout(completionTimeout);
                    }

                    const seenLabels = new Set();
                    const suggestions = [];
                    localItems.concat(remoteItems).forEach(item => {
                        const label = typeof item.label === 'string' ? item.label : item.label.label;
                        if (!seenLabels.has(label)) {
                            seenLabels.add(label);
                            suggestions.push(item);
                        }
                    });
                    return { suggestions };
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
                value: '',
                language: 'java',
                theme: 'vscode-match', // Динамически подстраиваем под тему VS Code
                minimap: { enabled: false },
                automaticLayout: true,
                fontSize: 13,
                scrollBeyondLastLine: false,
                quickSuggestions: { other: true, comments: false, strings: false },
                suggestOnTriggerCharacters: true,
                wordBasedSuggestions: 'currentDocument',
                tabCompletion: 'on',
                snippetSuggestions: 'top',
                acceptSuggestionOnEnter: 'on',
                parameterHints: { enabled: true, cycle: true }
            });
            while (pendingPanelActions.length > 0) {
                handlePanelAction(pendingPanelActions.shift());
            }
            insertTemplateBtn.disabled = false;
            registerClassBtn.disabled = false;

            templateType.addEventListener('change', () => {
                classNameInput.value = CLASS_NAME_DEFAULTS[templateType.value] || 'MyClass';
                registrationType.value = templateType.value;
            });

            insertTemplateBtn.addEventListener('click', () => {
                insertClassTemplate(templateType.value, classNameInput.value.trim());
            });

            registerClassBtn.addEventListener('click', registerClassInGame);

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
            let code = (typeof customCode === 'string') ? customCode : (window.editor ? window.editor.getValue() : '');
            code = code.trim();
            if (code !== '' && ws.readyState === WebSocket.OPEN) {
                output.textContent += '\\n[Выполняю]:\\n' + code;
                output.scrollTop = output.scrollHeight;
                ws.send(code);
                if (typeof customCode !== 'string' && window.editor) {
                    window.editor.setValue(''); // Очищаем редактор после отправки
                }
            }
        }

        function handlePanelAction(message) {
            if (message.command === 'run') {
                sendCode();
            } else if (message.command === 'insertTemplate') {
                insertClassTemplate(message.templateKey, message.className);
            } else if (message.command === 'registerClass') {
                registerClassInGame(message.source, message.className);
            }
        }

        function registerClassInGame(sourceOverride, classNameOverride) {
            const usesExternalSource = typeof sourceOverride === 'string';
            const editorCode = usesExternalSource
                ? sourceOverride.trim()
                : (window.editor ? window.editor.getValue().trim() : '');
            const className = (typeof classNameOverride === 'string' && classNameOverride.trim()
                ? classNameOverride
                : classNameInput.value).trim();
            classNameInput.value = className;
            if (!/^[A-Za-z_$][A-Za-z0-9_$]*$/.test(className)) {
                output.textContent += '\\nUse a valid Java class name before registering it.';
                output.scrollTop = output.scrollHeight;
                return;
            }

            const inferredType = detectRegistrationType(editorCode, className);
            const selectedType = usesExternalSource || registrationType.value === 'auto'
                ? inferredType
                : registrationType.value;
            const registrationCalls = {
                structure: 'game.registerCreator("' + className + '", ' + className + '.class);',
                packetHandler: 'game.registerPacketHandler("' + className + '", ' + className + '.class);',
                targetSelector: 'game.registerRoutingTargetSelector("' + className + '", ' + className + '.class);',
                routingPredicate: 'game.registerPacketRoutingPredicate("' + className + '", ' + className + '.class);'
            };
            const registration = registrationCalls[selectedType];
            if (!registration) {
                output.textContent += '\\nCould not detect the class type. Choose a registration type or include its class declaration in the editor.';
                output.scrollTop = output.scrollHeight;
                return;
            }

            const hasClassInEditor = classDeclarationHeader(editorCode, className) !== null;
            const codeToRun = hasClassInEditor ? editorCode + '\\n' + registration : registration;
            if (ws.readyState !== WebSocket.OPEN) {
                output.textContent += '\\nConnect to the game before registering a class.';
                output.scrollTop = output.scrollHeight;
                return;
            }

            sendCode(codeToRun);
            if (hasClassInEditor && !usesExternalSource && window.editor) window.editor.setValue('');
        }

        function classDeclarationHeader(source, className) {
            for (const keyword of ['class ', 'record ', 'enum ']) {
                const marker = keyword + className;
                const index = source.indexOf(marker);
                if (index < 0) continue;

                const preceding = source[index - 1];
                if (preceding && /[A-Za-z0-9_$]/.test(preceding)) continue;

                const declarationStart = index + marker.length;
                const declarationEnd = source.indexOf('{', declarationStart);
                if (declarationEnd >= 0)
                    return source.slice(declarationStart, declarationEnd);
            }
            return null;
        }

        function detectRegistrationType(source, className) {
            const header = classDeclarationHeader(source, className);
            if (header === null) return null;

            const implementsIndex = header.indexOf('implements ');
            if (implementsIndex < 0) return null;

            const interfaces = header.slice(implementsIndex + 'implements '.length)
                .split(',')
                .map(type => type.trim().replace(/<.*$/, '').split('.').pop());
            const candidates = [];
            if (interfaces.includes('Behavior')) candidates.push('structure');
            if (interfaces.includes('PacketHandler') && !interfaces.includes('Behavior')) candidates.push('packetHandler');
            if (interfaces.includes('RoutingTargetSelector')) candidates.push('targetSelector');
            if (interfaces.includes('PacketRoutingPredicate')) candidates.push('routingPredicate');
            return candidates.length === 1 ? candidates[0] : null;
        }

        sendBtn.addEventListener('click', sendCode);

        // Слушаем сообщения от Extension Host (например, запуск кода из нативного редактора)
        window.addEventListener('message', event => {
            const message = event.data;
            if (message.command === 'eval') {
                sendCode(message.code);
            } else if (message.command === 'run') {
                if (window.editor) handlePanelAction(message);
                else pendingPanelActions.push(message);
            } else if (message.command === 'insertTemplate') {
                if (window.editor) handlePanelAction(message);
                else pendingPanelActions.push(message);
            } else if (message.command === 'registerClass') {
                if (window.editor) handlePanelAction(message);
                else pendingPanelActions.push(message);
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