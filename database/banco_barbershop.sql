CREATE DATABASE IF NOT EXISTS barbershop;

USE barbershop;

CREATE TABLE IF NOT EXISTS cliente (
                                       id INT AUTO_INCREMENT PRIMARY KEY,
                                       nome VARCHAR(120) NOT NULL,
    telefone VARCHAR(30),
    cpf VARCHAR(20)
    );

CREATE TABLE IF NOT EXISTS servico (
                                       id INT AUTO_INCREMENT PRIMARY KEY,
                                       nome VARCHAR(120) NOT NULL,
    preco DECIMAL(10,2) DEFAULT 0,
    duracao INT DEFAULT 30
    );

CREATE TABLE IF NOT EXISTS agendamento (
                                           id INT AUTO_INCREMENT PRIMARY KEY,
                                           id_cliente INT,
                                           id_servico INT,
                                           cliente VARCHAR(120) NOT NULL,
    servico VARCHAR(120) NOT NULL,
    data DATE NOT NULL,
    hora TIME NOT NULL,
    status VARCHAR(50) DEFAULT 'Agendado',

    FOREIGN KEY(id_cliente) REFERENCES cliente(id),
    FOREIGN KEY(id_servico) REFERENCES servico(id)
    );

CREATE TABLE IF NOT EXISTS usuario (
                                       id INT AUTO_INCREMENT PRIMARY KEY,
                                       usuario VARCHAR(50) UNIQUE,
    senha VARCHAR(100),
    nivel_acesso VARCHAR(50)
    );

INSERT IGNORE INTO usuario
(usuario, senha, nivel_acesso)
VALUES
('admin', '123', 'Administrador');