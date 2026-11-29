(() => {
  const SYMBOLS = { add: '+', subtract: '−', multiply: '×', divide: '÷' };
  const KEY_TO_OP = { '+': 'add', '-': 'subtract', '*': 'multiply', '/': 'divide' };
  const MAX_DIGITS = 15;

  const state = { current: '0', prev: null, op: null, waiting: false, justEvaluated: false, error: false };

  const displayEl = document.getElementById('display');
  const exprEl = document.getElementById('expression');

  function compute(a, b, op) {
    switch (op) {
      case 'add': return a + b;
      case 'subtract': return a - b;
      case 'multiply': return a * b;
      case 'divide': return b === 0 ? null : a / b;
      default: return null;
    }
  }

  const fmt = (n) => String(parseFloat(n.toPrecision(12)));

  function render(expression = '') {
    displayEl.textContent = state.current;
    exprEl.textContent = expression || (state.op ? `${state.prev} ${SYMBOLS[state.op]}` : '');
  }

  function showError() {
    Object.assign(state, { current: 'Error', prev: null, op: null, waiting: false, justEvaluated: false, error: true });
    render();
  }

  function clear() {
    Object.assign(state, { current: '0', prev: null, op: null, waiting: false, justEvaluated: false, error: false });
    render();
  }

  function inputDigit(d) {
    if (state.error) clear();
    if (state.waiting || state.justEvaluated) {
      state.current = d;
      state.waiting = false;
      state.justEvaluated = false;
    } else if (state.current.replace(/[-.]/g, '').length < MAX_DIGITS) {
      state.current = state.current === '0' ? d : state.current + d;
    }
    render();
  }

  function inputDecimal() {
    if (state.error) clear();
    if (state.waiting || state.justEvaluated) {
      state.current = '0.';
      state.waiting = false;
      state.justEvaluated = false;
    } else if (!state.current.includes('.')) {
      state.current += '.';
    }
    render();
  }

  function setOperator(op) {
    if (state.error) return;
    if (state.op && !state.waiting) {
      const r = compute(state.prev, parseFloat(state.current), state.op);
      if (r === null) return showError();
      state.current = fmt(r);
    }
    state.prev = parseFloat(state.current);
    state.op = op;
    state.waiting = true;
    state.justEvaluated = false;
    render();
  }

  function evaluate() {
    if (state.error || !state.op || state.waiting) return;
    const b = parseFloat(state.current);
    const r = compute(state.prev, b, state.op);
    if (r === null) return showError();
    const expression = `${state.prev} ${SYMBOLS[state.op]} ${b} =`;
    state.current = fmt(r);
    state.prev = null;
    state.op = null;
    state.justEvaluated = true;
    render(expression);
  }

  function del() {
    if (state.error) return clear();
    if (state.waiting || state.justEvaluated) return;
    state.current = state.current.slice(0, -1);
    if (state.current === '' || state.current === '-') state.current = '0';
    render();
  }

  // Button wiring
  document.querySelectorAll('.keys button').forEach((btn) => {
    const key = btn.id.replace('btn-', '');
    btn.addEventListener('click', () => {
      if (/^\d$/.test(key)) inputDigit(key);
      else if (key === 'decimal') inputDecimal();
      else if (key === 'equals') evaluate();
      else if (key === 'clear') clear();
      else if (key === 'delete') del();
      else setOperator(key);
    });
  });

  // Keyboard support
  document.addEventListener('keydown', (e) => {
    if (/^\d$/.test(e.key)) inputDigit(e.key);
    else if (e.key === '.') inputDecimal();
    else if (KEY_TO_OP[e.key]) setOperator(KEY_TO_OP[e.key]);
    else if (e.key === 'Enter' || e.key === '=') { e.preventDefault(); evaluate(); }
    else if (e.key === 'Backspace') del();
    else if (e.key === 'Escape') clear();
  });

  render();
})();