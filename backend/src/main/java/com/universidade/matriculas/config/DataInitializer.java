package com.universidade.matriculas.config;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import com.universidade.matriculas.model.Aluno;
import com.universidade.matriculas.model.Curriculo;
import com.universidade.matriculas.model.Curso;
import com.universidade.matriculas.model.Disciplina;
import com.universidade.matriculas.model.PeriodoMatricula;
import com.universidade.matriculas.model.Professor;
import com.universidade.matriculas.model.Secretario;
import com.universidade.matriculas.repository.AlunoRepository;
import com.universidade.matriculas.repository.CurriculoRepository;
import com.universidade.matriculas.repository.CursoRepository;
import com.universidade.matriculas.repository.DisciplinaRepository;
import com.universidade.matriculas.repository.ProfessorRepository;
import com.universidade.matriculas.repository.SecretarioRepository;

/**
 * Popula o banco na primeira execução:
 * - sempre garante um usuário da secretaria (admin);
 * - opcionalmente (app.seed.dados-exemplo=true) cria curso, professores, alunos, disciplinas
 *   e um currículo com período de matrículas aberto, para facilitar a demonstração.
 */
@Component
public class DataInitializer implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

    private final SecretarioRepository secretarioRepository;
    private final ProfessorRepository professorRepository;
    private final AlunoRepository alunoRepository;
    private final CursoRepository cursoRepository;
    private final DisciplinaRepository disciplinaRepository;
    private final CurriculoRepository curriculoRepository;
    private final PasswordEncoder encoder;

    @Value("${app.seed.admin-login:admin}")
    private String adminLogin;

    @Value("${app.seed.admin-senha:admin123}")
    private String adminSenha;

    @Value("${app.seed.dados-exemplo:true}")
    private boolean dadosExemplo;

    public DataInitializer(SecretarioRepository secretarioRepository, ProfessorRepository professorRepository,
            AlunoRepository alunoRepository, CursoRepository cursoRepository,
            DisciplinaRepository disciplinaRepository, CurriculoRepository curriculoRepository,
            PasswordEncoder encoder) {
        this.secretarioRepository = secretarioRepository;
        this.professorRepository = professorRepository;
        this.alunoRepository = alunoRepository;
        this.cursoRepository = cursoRepository;
        this.disciplinaRepository = disciplinaRepository;
        this.curriculoRepository = curriculoRepository;
        this.encoder = encoder;
    }

    @Override
    public void run(String... args) {
        if (secretarioRepository.count() == 0) {
            secretarioRepository.save(new Secretario("Secretaria Acadêmica", "secretaria@universidade.edu",
                    adminLogin, encoder.encode(adminSenha)));
            log.info("Usuário da secretaria criado: login='{}'", adminLogin);
        }

        if (dadosExemplo && cursoRepository.count() == 0) {
            criarDadosExemplo();
        }
    }

    private void criarDadosExemplo() {
        Professor ana = professorRepository.save(new Professor("Ana Souza", "ana@universidade.edu", "prof.ana",
                encoder.encode("prof123"), "Computação"));
        Professor carlos = professorRepository.save(new Professor("Carlos Lima", "carlos@universidade.edu",
                "prof.carlos", encoder.encode("prof123"), "Computação"));

        Curso curso = cursoRepository.save(new Curso("Engenharia de Software", 240));

        List<Disciplina> disciplinas = new ArrayList<>();
        disciplinas.add(new Disciplina("ES101", "Algoritmos e Estruturas de Dados", 4, 850.0, curso.getId(), ana.getId()));
        disciplinas.add(new Disciplina("ES102", "Programação Orientada a Objetos", 4, 850.0, curso.getId(), ana.getId()));
        disciplinas.add(new Disciplina("ES103", "Banco de Dados", 4, 800.0, curso.getId(), carlos.getId()));
        disciplinas.add(new Disciplina("ES104", "Engenharia de Requisitos", 4, 780.0, curso.getId(), carlos.getId()));
        disciplinas.add(new Disciplina("ES105", "Arquitetura de Software", 4, 820.0, curso.getId(), ana.getId()));
        disciplinas.add(new Disciplina("ES201", "Computação em Nuvem", 2, 500.0, curso.getId(), carlos.getId()));
        disciplinas.add(new Disciplina("ES202", "Inteligência Artificial", 2, 520.0, curso.getId(), ana.getId()));
        disciplinas.add(new Disciplina("ES203", "Empreendedorismo", 2, 400.0, curso.getId(), carlos.getId()));
        disciplinas = disciplinaRepository.saveAll(disciplinas);
        disciplinas.forEach(d -> curso.adicionarDisciplina(d.getId()));
        cursoRepository.save(curso);

        String[][] alunos = {
                { "João Pereira", "aluno1", "2027001" },
                { "Maria Oliveira", "aluno2", "2027002" },
                { "Pedro Santos", "aluno3", "2027003" },
                { "Beatriz Costa", "aluno4", "2027004" } };
        for (String[] a : alunos) {
            alunoRepository.save(new Aluno(a[0], a[1] + "@universidade.edu", a[1], encoder.encode("aluno123"), a[2],
                    curso.getId()));
        }

        LocalDate hoje = LocalDate.now();
        PeriodoMatricula periodo = new PeriodoMatricula(hoje.minusDays(1), hoje.plusDays(30));
        periodo.abrir();
        String semestre = (hoje.getMonthValue() <= 6 ? hoje.getYear() + "/2" : (hoje.getYear() + 1) + "/1");
        curriculoRepository.save(new Curriculo(semestre,
                disciplinas.stream().map(Disciplina::getId).toList(), periodo));

        log.info("Dados de exemplo criados. Logins: prof.ana/prof123, prof.carlos/prof123, aluno1..aluno4/aluno123");
    }
}
