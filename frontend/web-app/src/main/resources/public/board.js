const FILES = ['a', 'b', 'c', 'd', 'e', 'f', 'g', 'h'];
const PIECE_LETTERS = { Pawn: 'p', Knight: 'n', Bishop: 'b', Rook: 'r', Queen: 'q', King: 'k' };
const PIECE_NAMES = { Queen: 'Dama', Rook: 'Torre', Bishop: 'Alfil', Knight: 'Caballo' };

function spriteOf(piece) {
  const color = piece.startsWith('White') ? 'w' : 'b';
  return color + PIECE_LETTERS[piece.replace(/^(White|Black)/, '')];
}

function pieceSvg(piece) {
  return `<svg viewBox="0 0 40 40" aria-hidden="true"><use href="/pieces/staunty.svg#${spriteOf(piece)}"></use></svg>`;
}

class Board {
  constructor(element, flipped, onSquare) {
    this.element = element;
    this.squares = new Map();
    this.order(flipped).forEach(name => this.element.append(this.squareOf(name, onSquare)));
    document.getElementById('ranks').innerHTML = this.ranks(flipped).map(rank => `<span>${rank}</span>`).join('');
    document.getElementById('files').innerHTML = (flipped ? [...FILES].reverse() : FILES).map(file => `<span>${file}</span>`).join('');
  }

  ranks(flipped) {
    const ranks = [8, 7, 6, 5, 4, 3, 2, 1];
    return flipped ? ranks.reverse() : ranks;
  }

  order(flipped) {
    const names = this.ranks(false).flatMap(rank => FILES.map(file => file + rank));
    return flipped ? names.reverse() : names;
  }

  squareOf(name, onSquare) {
    const square = document.createElement('div');
    const light = (FILES.indexOf(name[0]) + Number(name[1])) % 2 === 0;
    square.className = light ? 'square light' : 'square';
    square.dataset.square = name;
    square.addEventListener('click', () => onSquare(name));
    this.squares.set(name, square);
    return square;
  }

  show(board, marks) {
    this.squares.forEach((square, name) => {
      const piece = board[name];
      square.innerHTML = piece ? pieceSvg(piece) : '';
      square.setAttribute('aria-label', name + (piece ? ' ' + piece : ''));
      square.classList.toggle('last', marks.last.includes(name));
      square.classList.toggle('selected', marks.selected === name);
      square.classList.toggle('movable', marks.movable.includes(name));
      square.classList.toggle('target', marks.targets.includes(name) && !piece);
      square.classList.toggle('capture', marks.targets.includes(name) && Boolean(piece));
    });
  }
}
