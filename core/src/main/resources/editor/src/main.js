import * as monaco from 'monaco-editor';

const app = document.getElementById('app');

app.innerHTML = `
  <div class="page">
    <div class="toolbar">
      <button id="runBtn" disabled>Отправить код (Подключение...)</button>
    </div>
    <div id="editor" class="editor"></div>
    <div id="output" class="output">Ожидание подключения к игре...</div>
  </div>
`;

const output = document.getElementById('output');
const runBtn = document.getElementById('runBtn');

monaco.languages.registerCompletionItemProvider('java', {
  triggerCharacters: ['.', ' '],
  provideCompletionItems: async (model, position) => {
    const code = model.getValue();
    const res = await fetch('http://localhost:8080/complete', {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ code, position })
    });
    const items = await res.json();
    return { suggestions: items };
  }
});

const editor = monaco.editor.create(document.getElementById('editor'), {
  value: `logger.println("hello world");`,
  language: 'java',
  theme: 'vs-dark',
  automaticLayout: true,
  fontSize: 14,
  minimap: { enabled: false }
});

// Инициализируем WebSocket.
// Замени '/ws' на тот эндпоинт, который ты настроишь в Javalin: app.ws("/ws", ...)
const socket = new WebSocket('ws://localhost:8080/ws');

// Событие: Соединение успешно установлено
socket.onopen = () => {
  output.textContent = 'Соединение с сервером установлено. Готово к работе.';
  runBtn.textContent = 'Отправить код';
  runBtn.disabled = false; // Включаем кнопку
};

// Событие: Получено сообщение от Javalin сервера (из игры)
socket.onmessage = (event) => {
   const currentText = output.textContent;
  // Если это первое сообщение после нажатия кнопки, заменяем текст "Выполняется..."
  if (currentText === 'Выполняется...') {
    output.textContent = event.data;
  } else {
    // Иначе добавляем новую строку (полезно для потокового вывода логов)
    output.textContent = currentText + '\n' + event.data;
  }

  // Автоматическая прокрутка консоли вниз при добавлении новых строк
  output.scrollTop = output.scrollHeight;
};

// Событие: Ошибка сети
socket.onerror = (error) => {
  output.textContent += '\n[Ошибка WebSocket]: проверь консоль браузера.';
  console.error("WebSocket Error: ", error);
};

// Событие: Соединение разорвано (например, игра закрылась)
socket.onclose = () => {
  output.textContent += '\n[Соединение с игрой разорвано]';
  runBtn.textContent = 'Нет связи';
  runBtn.disabled = true; // Блокируем кнопку
};

// Обработка нажатия на кнопку
runBtn.addEventListener('click', () => {
  const code = editor.getValue();

  if (socket.readyState === WebSocket.OPEN) {
    output.textContent = 'Выполняется...'; // Очищаем старый вывод перед новым запуском
    socket.send(code);
  } else {
    output.textContent = 'Ошибка: WebSocket не подключен. Перезагрузи страницу или игру.';
  }
});