-- A quiz to start with. The teacher can change every question.
INSERT INTO questions (number, text, option_a, option_b, option_c, option_d, answer) VALUES
(1, 'Quantos bits tem um byte?', '4', '8', '16', '32', 1),
(2, 'Qual destas linguagens roda na JVM?', 'Kotlin', 'Go', 'Rust', 'Swift', 0),
(3, 'Quanto vale 1010 em decimal?', '8', '9', '10', '12', 2),
(4, 'Qual comando SQL busca dados?', 'INSERT', 'UPDATE', 'DROP', 'SELECT', 3),
(5, 'Qual estrutura atende primeiro quem chegou primeiro?', 'Pilha', 'Fila', 'Árvore', 'Grafo', 1),
(6, 'O que significa a sigla CPU?', 'Unidade central de processamento', 'Controle de programas do usuário', 'Cópia primária única', 'Código padrão universal', 0),
(7, 'Qual é a complexidade da busca binária?', 'O(1)', 'O(n)', 'O(log n)', 'O(n²)', 2),
(8, 'Qual porta o HTTPS usa por padrão?', '21', '80', '3306', '443', 3),
(9, 'Quem escreveu o primeiro algoritmo para uma máquina?', 'Alan Turing', 'Ada Lovelace', 'Grace Hopper', 'Bill Gates', 1),
(10, 'Qual palavra do Java impede que uma classe tenha filhas?', 'final', 'static', 'private', 'void', 0);
