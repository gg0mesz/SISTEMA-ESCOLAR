package com.example.projeto;

import com.example.entity.*;
import com.example.projeto.controller.CadastroController;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class ProjetoApplicationTests {

	@Autowired
	private CadastroController cadastroController;

	@Test
	void contextLoads() {
		assertNotNull(cadastroController);
	}

	@Test
	void testWeightedAverageCalculation() {
		Materia materia = new Materia(101, "Cálculo I", "Matemática básica");
		Turma turma = new Turma(201, materia, 30);
		Aluno aluno = new Aluno("João Teste", 12345, "Endereço Teste", "foto.png", "joao@test.com", "senha123", 2026999L);
		
		Inscricao inscricao = new Inscricao(turma, aluno, LocalDate.now());
		
		// Test default equal weights {1.0, 1.0, 1.0}
		inscricao.setNota(7.0f, 1);
		inscricao.setNota(8.0f, 2);
		inscricao.setNota(9.0f, 3);
		inscricao.atualizarMedia();
		assertEquals(8.0f, inscricao.getMedia(), 0.01f);
		
		// Test custom weights {2.0f, 3.0f, 5.0f}
		inscricao.setPesos(new float[]{2.0f, 3.0f, 5.0f});
		inscricao.setNota(6.0f, 1); // 6 * 2 = 12
		inscricao.setNota(7.0f, 2); // 7 * 3 = 21
		inscricao.setNota(8.0f, 3); // 8 * 5 = 40
		// Total: 73 / 10 = 7.3
		inscricao.atualizarMedia();
		assertEquals(7.3f, inscricao.getMedia(), 0.01f);
	}

	@Test
	void testTurmaCapacityExceeded() {
		Materia materia = new Materia(102, "Algoritmos", "Computação");
		Turma turma = new Turma(202, materia, 2); // Capacity is 2
		
		Aluno a1 = new Aluno("Aluno 1", 111, "End", "foto", "a1@test.com", "pass", 2026111L);
		Aluno a2 = new Aluno("Aluno 2", 222, "End", "foto", "a2@test.com", "pass", 2026222L);
		Aluno a3 = new Aluno("Aluno 3", 333, "End", "foto", "a3@test.com", "pass", 2026333L);
		
		// Enrolling first 2 should succeed
		assertDoesNotThrow(() -> new Inscricao(turma, a1, LocalDate.now()));
		assertDoesNotThrow(() -> new Inscricao(turma, a2, LocalDate.now()));
		
		// Enrolling the 3rd should throw exception
		Exception exception = assertThrows(ArrayIndexOutOfBoundsException.class, () -> {
			new Inscricao(turma, a3, LocalDate.now());
		});
		
		assertEquals("Turma Cheia", exception.getMessage());
	}

	@Test
	void testPeriodAdvancementAndEnrolling() {
		Materia m1 = new Materia(101, "Cálculo I", "Matemática");
		Materia m2 = new Materia(102, "Algoritmos", "Computação");
		Turma t1 = new Turma(201, m1, 10);
		Turma t2 = new Turma(202, m2, 10);
		
		Aluno aluno = new Aluno("João Avanço", 54321, "End", "foto", "joao@avanco.com", "pass", 2026002L);
		assertEquals(1, aluno.getPeriodoAtivo());
		
		// Enroll in period 1
		Inscricao i1 = new Inscricao(t1, aluno, LocalDate.now());
		assertEquals(1, aluno.getPeriodo(0).size());
		
		// Complete period 1
		aluno.completarPeriodo();
		assertEquals(2, aluno.getPeriodoAtivo());
		
		// Should be able to enroll in a class in period 2
		Inscricao i2 = new Inscricao(t2, aluno, LocalDate.now());
		assertEquals(1, aluno.getPeriodo(1).size());
		assertEquals(t2.getCodigo(), aluno.getPeriodo(1).get(0).getID());
		
		// Period 1 enrollments should remain unchanged
		assertEquals(1, aluno.getPeriodo(0).size());
		assertEquals(t1.getCodigo(), aluno.getPeriodo(0).get(0).getID());
	}

	@Test
	void testProfessorRequisicaoAssociation() {
		Materia materia = new Materia(103, "Física Geral", "Física");
		Turma turma = new Turma(203, materia, 30);
		Professor professor = new Professor("Prof Teste", 98765, "Endereço Prof", "prof.png", "prof@test.com", "senhaProf", 1001L, 5000.0f);
		
		Requisicao requisicao = new Requisicao(turma, professor, LocalDate.now());
		
		assertEquals(1001L, requisicao.getIDProf());
		assertEquals(203, requisicao.getIDTurma());
		
		// Check collections updated
		assertTrue(professor.getTurmas().contains(requisicao));
	}
}
