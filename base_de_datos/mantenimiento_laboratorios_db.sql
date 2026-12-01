-- phpMyAdmin SQL Dump
-- version 5.2.1
-- https://www.phpmyadmin.net/
--
-- Servidor: 127.0.0.1
-- Tiempo de generación: 23-11-2026 a las 04:15:35
-- Versión del servidor: 10.4.32-MariaDB
-- Versión de PHP: 8.2.12

SET SQL_MODE = "NO_AUTO_VALUE_ON_ZERO";
START TRANSACTION;
SET time_zone = "+00:00";


/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!40101 SET NAMES utf8mb4 */;

--
-- Base de datos: `mantenimiento_laboratorios_db`
--

-- --------------------------------------------------------

--
-- Estructura de tabla para la tabla `equipo`
--

CREATE TABLE `equipo` (
  `id` bigint(20) NOT NULL,
  `codigo_patrimonial` varchar(50) NOT NULL,
  `estado` enum('AVERIADO','EN_MANTENIMIENTO','OPERATIVO') NOT NULL,
  `marca` varchar(80) DEFAULT NULL,
  `modelo` varchar(80) DEFAULT NULL,
  `nombre` varchar(100) NOT NULL,
  `laboratorio_id` bigint(20) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Volcado de datos para la tabla `equipo`
--

INSERT INTO `equipo` (`id`, `codigo_patrimonial`, `estado`, `marca`, `modelo`, `nombre`, `laboratorio_id`) VALUES
(4, 'EQ-77c0b3d2', 'AVERIADO', 'Lenovo', 'ThinkCentre', 'Computadora de escritorio', 5),
(102, 'EQ-POSTMAN-001', 'AVERIADO', 'Lenovo', 'ThinkCentre', 'Computadora de escritorio', 11),
(112, 'EQ-2360d148', 'AVERIADO', 'Lenovo', 'ThinkCentre', 'Computadora de escritorio', 23),
(117, 'EQ-4a6c39faad17', 'AVERIADO', 'Lenovo', 'ThinkCentre', 'Computadora de escritorio', 29),
(118, 'AZ-7773D2', 'AVERIADO', 'ASUS', 'ThinkCentre', 'Computadora de oficina', 5),
(123, 'EQ-17c109adc678', 'AVERIADO', 'Lenovo', 'ThinkCentre', 'Computadora de escritorio', 37),
(128, 'EQ-c42267f392b1', 'AVERIADO', 'Lenovo', 'ThinkCentre', 'Computadora de escritorio', 45),
(133, 'EQ-8796c9cb03a6', 'AVERIADO', 'Lenovo', 'ThinkCentre', 'Computadora de escritorio', 55);

-- --------------------------------------------------------

--
-- Estructura de tabla para la tabla `laboratorio`
--

CREATE TABLE `laboratorio` (
  `id` bigint(20) NOT NULL,
  `codigo` varchar(30) NOT NULL,
  `nombre` varchar(100) NOT NULL,
  `ubicacion` varchar(150) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Volcado de datos para la tabla `laboratorio`
--

INSERT INTO `laboratorio` (`id`, `codigo`, `nombre`, `ubicacion`) VALUES
(5, 'LAB-77c0b3d2', 'Laboratorio de informática', 'Pabellón A, segundo piso'),
(11, 'LAB-EQUIPOS-001', 'Laboratorio de redes', 'Pabellón C'),
(12, 'LAB-ANG-001', 'Laboratorio de robótica', 'Pabellón B, tercer piso'),
(23, 'LAB-2360d148', 'Laboratorio de informática', 'Pabellón A, segundo piso'),
(29, 'LAB-4a6c39faad17', 'Laboratorio de informática', 'Pabellón A, segundo piso'),
(30, 'LAB-ANG-002', 'Laboratorio de soluciones web', 'Pabellón C, tercer piso'),
(31, 'LAB-77uhjkl', 'Laboratorio de Soluciones', 'Pabellón D, piso 4'),
(37, 'LAB-17c109adc678', 'Laboratorio de informática', 'Pabellón A, segundo piso'),
(45, 'LAB-c42267f392b1', 'Laboratorio de informática', 'Pabellón A, segundo piso'),
(47, 'LAB-PERMISO-023', 'Laboratorio de permiso', 'Pabellón B'),
(55, 'LAB-8796c9cb03a6', 'Laboratorio de informática', 'Pabellón A, segundo piso'),
(56, 'LAB-EVIDENCIA-023', 'Laboratorio de Evidencias', 'Pabellón B, segundo piso');

-- --------------------------------------------------------

--
-- Estructura de tabla para la tabla `solicitud_mantenimiento`
--

CREATE TABLE `solicitud_mantenimiento` (
  `id` bigint(20) NOT NULL,
  `descripcion` varchar(1000) NOT NULL,
  `estado` enum('EN_PROCESO','FINALIZADA','PENDIENTE') NOT NULL,
  `fecha_registro` datetime(6) NOT NULL,
  `prioridad` enum('ALTA','BAJA','MEDIA') NOT NULL,
  `equipo_id` bigint(20) NOT NULL,
  `solicitante_id` bigint(20) NOT NULL,
  `tecnico_id` bigint(20) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Volcado de datos para la tabla `solicitud_mantenimiento`
--

INSERT INTO `solicitud_mantenimiento` (`id`, `descripcion`, `estado`, `fecha_registro`, `prioridad`, `equipo_id`, `solicitante_id`, `tecnico_id`) VALUES
(3, 'La computadora no enciende', 'EN_PROCESO', '2026-10-25 22:37:11.000000', 'ALTA', 4, 4, 5),
(6, 'La computadora no enciende', 'FINALIZADA', '2026-11-06 23:27:23.000000', 'ALTA', 102, 9, 10),
(7, 'Se deben borrar correos antiguos.', 'FINALIZADA', '2026-11-07 22:21:07.000000', 'MEDIA', 4, 9, 10),
(18, 'La computadora no enciende', 'EN_PROCESO', '2026-11-07 22:37:19.000000', 'ALTA', 117, 42, 43),
(19, 'Falla del teclado.', 'FINALIZADA', '2026-11-10 20:41:05.000000', 'BAJA', 102, 9, 10),
(20, 'El equipo no prende.', 'EN_PROCESO', '2026-11-10 20:43:44.000000', 'BAJA', 118, 11, 10),
(24, 'La computadora no enciende', 'EN_PROCESO', '2026-11-22 20:17:38.000000', 'ALTA', 123, 55, 56),
(28, 'La computadora no enciende', 'EN_PROCESO', '2026-11-22 20:49:32.000000', 'ALTA', 128, 76, 77),
(32, 'La computadora no enciende', 'EN_PROCESO', '2026-11-22 21:35:49.000000', 'ALTA', 133, 98, 99);

-- --------------------------------------------------------

--
-- Estructura de tabla para la tabla `usuario`
--

CREATE TABLE `usuario` (
  `id` bigint(20) NOT NULL,
  `activo` bit(1) NOT NULL,
  `email` varchar(120) NOT NULL,
  `nombre` varchar(100) NOT NULL,
  `password_hash` varchar(255) NOT NULL,
  `rol` varchar(20) NOT NULL,
  `username` varchar(50) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Volcado de datos para la tabla `usuario`
--

INSERT INTO `usuario` (`id`, `activo`, `email`, `nombre`, `password_hash`, `rol`, `username`) VALUES
(4, b'1', 'santiago_77c0b3d2@example.com', 'Santiago Lovón', '$2a$10$UzGBYe9qsNbyKnUH.QL.mOMIGaJPS3qWaWU0jNUeiqzbDukjHh7EK', 'RESPONSABLE', 'santiago_77c0b3d2'),
(5, b'1', 'tecnico_77c0b3d2@example.com', 'Ana Torres', '$2a$10$iVQi17RqH63svHqxx5Z/BugB8xNuE6U8gmkEW6a1FDq9EG175gG.S', 'TECNICO', 'tecnico_77c0b3d2'),
(9, b'1', 'responsable.solicitudes@example.com', 'Santiago Lovón', '$2a$10$d/LtevXrWzgRg6/knPn9K.HixzdTuPlI3yqCpaV1dvvGQMzvyzdmW', 'RESPONSABLE', 'responsable_solicitudes'),
(10, b'1', 'tecnico.solicitudes@example.com', 'Técnico de prueba', '$2a$10$WaKFgHGEHDIp12GtF3xsg./qfzfXTtSwBgTLO..3Qm.jpa8r705U2', 'TECNICO', 'tecnico_solicitudes'),
(11, b'1', 'admin.mantenimiento@example.com', 'Administrador de mantenimiento', '$2a$10$8TMiECzaoIoV3rtcpc15Sep/dFmghKYrLXrFRWR40jBYci.wpYb4G', 'ADMIN', 'admin_mantenimiento'),
(30, b'1', 'santiago_2360d148@example.com', 'Santiago Lovón', '$2a$10$zhxiJ6OOIEsds7R2mNwivus59I9nKNRBdSpfqjZjy0krHAaAeYmau', 'RESPONSABLE', 'santiago_2360d148'),
(31, b'1', 'tecnico_2360d148@example.com', 'Ana Torres', '$2a$10$Jalo0APRYiWXFBiq4sbsRuJBF6lJ99/mS0I/An/b98o.BONIDYXQ.', 'TECNICO', 'tecnico_2360d148'),
(32, b'1', 'santiago_f42cab4c@example.com', 'Santiago Lovón', '$2a$10$HLuGFHmj3vNL51MAgQqvmeh1qWz6MvlyrM6lookGC4xsRtwkeb.LS', 'RESPONSABLE', 'santiago_f42cab4c'),
(42, b'1', 'santiago_4a6c39faad17@example.com', 'Santiago Lovón', '$2a$10$uAHJJhDYeoeZ6JHU8l50xOFbjpmz39gSI2QDe.ZQFFMktAv7l0Hn2', 'RESPONSABLE', 'santiago_4a6c39faad17'),
(43, b'1', 'tecnico_4a6c39faad17@example.com', 'Ana Torres', '$2a$10$om9xCfEXjARz67SzYzsWgOY0tvNazXQ1rPzsAHzji4F7wFWlWHK8G', 'TECNICO', 'tecnico_4a6c39faad17'),
(44, b'1', 'admin_demo_4a6c39faad17@example.com', 'Administrador de demostración', '$2a$10$y8MITUSTDxW18m97sLD8ruJikGcrgUDcbWHf1/cISdBZ9blk9uVpa', 'ADMIN', 'admin_demo_4a6c39faad17'),
(45, b'1', 'santiago_dd9fcd68@example.com', 'Santiago Lovón', '$2a$10$fixWh5.eMyyfrL0fq9wNMe61tjyeEB/7nS4JeJ69lWJCLIJcRuZNS', 'RESPONSABLE', 'santiago_dd9fcd68'),
(55, b'1', 'santiago_17c109adc678@example.com', 'Santiago Lovón', '$2a$10$H3xDurISiTz7512szHeZIuOzSiRRS9o7PkKhTfKVtKGX8qreENBw6', 'RESPONSABLE', 'santiago_17c109adc678'),
(56, b'1', 'tecnico_17c109adc678@example.com', 'Ana Torres', '$2a$10$OO67hmfN3UZ1NbkAg6CUXuRpMoWgQ2BaJn.JVWwqm.CAxqW0LUou2', 'TECNICO', 'tecnico_17c109adc678'),
(57, b'1', 'admin_demo_17c109adc678@example.com', 'Administrador de demostración', '$2a$10$SD1eBy9WtEGpxnvpeaFDYOENviSm3maI.WnsHfL9c0X7PTRhXBzca', 'ADMIN', 'admin_demo_17c109adc678'),
(58, b'1', 'santiago_6a42f27d@example.com', 'Santiago Lovón', '$2a$10$o7QiGGsjS/8JKOWE11PoIOJzux.rE5QtYl2tWxcfUWW.sn5XiVRDS', 'RESPONSABLE', 'santiago_6a42f27d'),
(76, b'1', 'santiago_c42267f392b1@example.com', 'Santiago Lovón', '$2a$10$AAP8HY31rhgDLnwKMEpB8eqpGNRXTctGy2ulPHV4MQju.5VsJrUQW', 'RESPONSABLE', 'santiago_c42267f392b1'),
(77, b'1', 'tecnico_c42267f392b1@example.com', 'Ana Torres', '$2a$10$NCbLlvi9pzWlaM0lD0DW8ObacSn77JHjaGO5QDcXz9KqHUW8ejmxq', 'TECNICO', 'tecnico_c42267f392b1'),
(78, b'1', 'admin_demo_c42267f392b1@example.com', 'Administrador de demostración', '$2a$10$8d5VUJUTZTcSv3.N4Z.QnOnuatgacUxDUJHyffX2ZEES7j8jdMqfG', 'ADMIN', 'admin_demo_c42267f392b1'),
(79, b'1', 'santiago_e3344fe3@example.com', 'Santiago Lovón', '$2a$10$kEPLU7FpumIB3C.Jh7kxf.DWylSlMAallWzn3MsDYspaG/mxxmOy6', 'RESPONSABLE', 'santiago_e3344fe3'),
(80, b'1', 'santiagolovon199721@gmail.com', 'Santiago Lovón Quelopana', '$2a$10$MMnvmFOf3Glv1XwTR/DUtubHSF9.EyuwYoVLDAhADMZW7KQZTVN/q', 'RESPONSABLE', 'santiagolovon21'),
(98, b'1', 'santiago_8796c9cb03a6@example.com', 'Santiago Lovón', '$2a$10$BNBryPDwUsJdfwKC6fdVw.94NtQ3d4k8QNmaR6n/m0mwIapHpqAWm', 'RESPONSABLE', 'santiago_8796c9cb03a6'),
(99, b'1', 'tecnico_8796c9cb03a6@example.com', 'Ana Torres', '$2a$10$WXQb.N7V2kOlEf.WejtdVurwG8gMUekD979aMorjrDohOKq.XKOpS', 'TECNICO', 'tecnico_8796c9cb03a6'),
(100, b'1', 'admin_demo_8796c9cb03a6@example.com', 'Administrador de demostración', '$2a$10$Nyr0LBKEUQa.bkLFnEnf5.uFZBBH.DzYDwz7hEjJT4a/QnD/B5x3.', 'ADMIN', 'admin_demo_8796c9cb03a6'),
(101, b'1', 'santiago_e1f8f837@example.com', 'Santiago Lovón', '$2a$10$gCJnvWxtkVnjyfFKDURUYegYYI2kMBTGM1dvopVeGK3CEjw//eU4i', 'RESPONSABLE', 'santiago_e1f8f837');

--
-- Índices para tablas volcadas
--

--
-- Indices de la tabla `equipo`
--
ALTER TABLE `equipo`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `UKeh3mkaetgmkptyo93itl0xi9y` (`codigo_patrimonial`),
  ADD KEY `FK2ldmke9bg9xoo0515sucr89cm` (`laboratorio_id`);

--
-- Indices de la tabla `laboratorio`
--
ALTER TABLE `laboratorio`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `UK98nnrd1lsumv0ldamex3fgq7o` (`codigo`);

--
-- Indices de la tabla `solicitud_mantenimiento`
--
ALTER TABLE `solicitud_mantenimiento`
  ADD PRIMARY KEY (`id`),
  ADD KEY `FKp2xswvqstfwjo0ham0hkpde0o` (`equipo_id`),
  ADD KEY `FKir8qhhtnm17fm2w0g41qsu4bu` (`solicitante_id`),
  ADD KEY `FKnktfyeoqojsd8flyv1n5esrjn` (`tecnico_id`);

--
-- Indices de la tabla `usuario`
--
ALTER TABLE `usuario`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `UK5171l57faosmj8myawaucatdw` (`email`),
  ADD UNIQUE KEY `UK863n1y3x0jalatoir4325ehal` (`username`);

--
-- AUTO_INCREMENT de las tablas volcadas
--

--
-- AUTO_INCREMENT de la tabla `equipo`
--
ALTER TABLE `equipo`
  MODIFY `id` bigint(20) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=134;

--
-- AUTO_INCREMENT de la tabla `laboratorio`
--
ALTER TABLE `laboratorio`
  MODIFY `id` bigint(20) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=57;

--
-- AUTO_INCREMENT de la tabla `solicitud_mantenimiento`
--
ALTER TABLE `solicitud_mantenimiento`
  MODIFY `id` bigint(20) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=33;

--
-- AUTO_INCREMENT de la tabla `usuario`
--
ALTER TABLE `usuario`
  MODIFY `id` bigint(20) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=102;

--
-- Restricciones para tablas volcadas
--

--
-- Filtros para la tabla `equipo`
--
ALTER TABLE `equipo`
  ADD CONSTRAINT `FK2ldmke9bg9xoo0515sucr89cm` FOREIGN KEY (`laboratorio_id`) REFERENCES `laboratorio` (`id`);

--
-- Filtros para la tabla `solicitud_mantenimiento`
--
ALTER TABLE `solicitud_mantenimiento`
  ADD CONSTRAINT `FKir8qhhtnm17fm2w0g41qsu4bu` FOREIGN KEY (`solicitante_id`) REFERENCES `usuario` (`id`),
  ADD CONSTRAINT `FKnktfyeoqojsd8flyv1n5esrjn` FOREIGN KEY (`tecnico_id`) REFERENCES `usuario` (`id`),
  ADD CONSTRAINT `FKp2xswvqstfwjo0ham0hkpde0o` FOREIGN KEY (`equipo_id`) REFERENCES `equipo` (`id`);
COMMIT;

/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
