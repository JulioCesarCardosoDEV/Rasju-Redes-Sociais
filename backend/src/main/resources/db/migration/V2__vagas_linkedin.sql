-- Estrutura das vagas buscadas na API Monid. Cada usuário guarda uma vez cada vaga.
CREATE TABLE linkedin_vaga (
    id bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    usuario_id varchar(255) NOT NULL,
    job_id varchar(64) NOT NULL,
    titulo varchar(500) NOT NULL,
    empresa varchar(500) NOT NULL,
    localizacao varchar(500),
    publicada_em date,
    link varchar(2048),
    termo_busca varchar(255) NOT NULL,
    buscada_em timestamptz NOT NULL DEFAULT now(),
    CONSTRAINT uk_linkedin_vaga_usuario_job UNIQUE (usuario_id, job_id)
);

-- Vagas buscadas antes da existência da tabela, salvas no arquivo provisório.
INSERT INTO linkedin_vaga (usuario_id, job_id, titulo, empresa, localizacao, publicada_em, link, termo_busca) VALUES
    ('usuario-teste', '4454443099', 'Desenvolvedor(a) Fullstack + AWS | Júnior e Pleno | Exclusiva para PcD', 'Accenture Brasil', 'São Paulo, São Paulo, Brazil', '2026-11-30'::date, 'https://www.linkedin.com/jobs/view/4454443099/', 'desenvolvedor fullstack junior'),
    ('usuario-teste', '4475330847', 'Desenvolvedor Full-Stack JavaScript Júnior', '4DF Connect', 'São Paulo, São Paulo, Brazil', '2026-10-03'::date, 'https://www.linkedin.com/jobs/view/4475330847/', 'desenvolvedor fullstack junior'),
    ('usuario-teste', '4495187044', 'Engenheiro(a) Fullstack Java & Angular Júnior', 'Serasa Experian', 'São Paulo, São Paulo, Brazil', '2026-12-24'::date, 'https://www.linkedin.com/jobs/view/4495187044/', 'desenvolvedor fullstack junior'),
    ('usuario-teste', '4496378140', 'Desenvolvedor Full-Stack Júnior', 'Jobbol', 'Timbó, Santa Catarina, Brazil', '2026-11-30'::date, 'https://www.linkedin.com/jobs/view/4496378140/', 'desenvolvedor fullstack junior'),
    ('usuario-teste', '4502479783', 'JR Desenvolvimento Full Stack (Java e React) (Afirmativa para Pessoas com Deficiência - PCD)', 'ília', 'Brazil', '2026-12-17'::date, 'https://www.linkedin.com/jobs/view/4502479783/', 'desenvolvedor fullstack junior'),
    ('usuario-teste', '4493971011', 'Desenvolvedor(a) Fullstack Júnior (Exclusiva para pessoas com deficiência)', 'AZ Tecnologia em Gestão', 'Campo Grande, Mato Grosso do Sul, Brazil', '2026-11-24'::date, 'https://www.linkedin.com/jobs/view/4493971011/', 'desenvolvedor fullstack junior'),
    ('usuario-teste', '4493903280', 'Desenvolvedor(a) Full Stack Júnior', 'Voxcity Tecnologia', 'Criciúma, Santa Catarina, Brazil', '2026-11-23'::date, 'https://www.linkedin.com/jobs/view/4493903280/', 'desenvolvedor fullstack junior'),
    ('usuario-teste', '4480691969', '[Tech] Engenharia de Software Fullstack Júnior - Java/Angular | Agro', 'TOTVS', 'Assis, São Paulo, Brazil', '2026-10-23'::date, 'https://www.linkedin.com/jobs/view/4480691969/', 'desenvolvedor fullstack junior'),
    ('usuario-teste', '4481912600', 'JR Full Stack Software Engineer - Vaga Afirmativa PcD - Indaiatuba/SP', 'John Deere', 'Indaiatuba, São Paulo, Brazil', '2026-12-27'::date, 'https://www.linkedin.com/jobs/view/4481912600/', 'desenvolvedor fullstack junior'),
    ('usuario-teste', '4502452413', 'DESENVOLVEDOR FULL STACK JUNIOR', 'G4F', 'Brasília, Federal District, Brazil', '2026-12-17'::date, 'https://www.linkedin.com/jobs/view/4502452413/', 'desenvolvedor fullstack junior'),
    ('usuario-teste', '4497549658', 'Analista Desenvolvedor Java Júnior', 'ANBIMA', 'Rio de Janeiro, Rio de Janeiro, Brazil', '2026-12-26'::date, 'https://www.linkedin.com/jobs/view/4497549658/', 'desenvolvedor java junior'),
    ('usuario-teste', '4503857230', 'Desenvolvedor Java Web Júnior', 'Jobbol', 'Curitiba, Paraná, Brazil', '2026-12-23'::date, 'https://www.linkedin.com/jobs/view/4503857230/', 'desenvolvedor java junior'),
    ('usuario-teste', '4496484925', 'Desenvolvedor(a) Java Júnior', 'Softtek', 'Guarulhos, São Paulo, Brazil', '2026-12-07'::date, 'https://www.linkedin.com/jobs/view/4496484925/', 'desenvolvedor java junior'),
    ('usuario-teste', '4501624066', 'Desenvolvedor(a) Java', 'Capgemini', 'Greater Recife', '2026-12-16'::date, 'https://www.linkedin.com/jobs/view/4501624066/', 'desenvolvedor java junior'),
    ('usuario-teste', '4496809315', 'Engenheiro de Software Júnior', 'Kavak.com', 'Barueri, São Paulo, Brazil', '2026-12-07'::date, 'https://www.linkedin.com/jobs/view/4496809315/', 'desenvolvedor java junior'),
    ('usuario-teste', '4473753964', 'Desenvolvedor Java Junior', 'Bionexo', 'Blumenau, Santa Catarina, Brazil', '2026-09-30'::date, 'https://www.linkedin.com/jobs/view/4473753964/', 'desenvolvedor java junior'),
    ('usuario-teste', '4505000999', 'Analista Desenvolvedor Fullstack Jr', 'Minsait', 'Brasília, Federal District, Brazil', '2026-12-28'::date, 'https://www.linkedin.com/jobs/view/4505000999/', 'desenvolvedor java junior'),
    ('usuario-teste', '4404026219', 'Desenvolvedor (a) Backend Júnior/Pleno – IT BSM', 'BTG Pactual', 'São Paulo, São Paulo, Brazil', '2026-09-08'::date, 'https://www.linkedin.com/jobs/view/4404026219/', 'desenvolvedor java junior'),
    ('usuario-teste', '4504363323', 'Desenvolvedor Back-End Júnior', 'Jobbol', 'Manaus, Amazonas, Brazil', '2026-12-19'::date, 'https://www.linkedin.com/jobs/view/4504363323/', 'desenvolvedor backend junior'),
    ('usuario-teste', '4503301857', 'Desenvolvedor Back-End Jr | .NET', 'Webmotors', 'São Paulo, São Paulo, Brazil', '2026-12-19'::date, 'https://www.linkedin.com/jobs/view/4503301857/', 'desenvolvedor backend junior'),
    ('usuario-teste', '4494594798', 'Desenvolvedor Junior / São José do Rio Preto', 'Sifra Group', 'São José do Rio Preto, São Paulo, Brazil', '2026-12-01'::date, 'https://www.linkedin.com/jobs/view/4494594798/', 'desenvolvedor backend junior'),
    ('usuario-teste', '4502087670', 'Desenvolvedor Junior', 'Androclinic', 'Greater Florianopolis', '2026-12-18'::date, 'https://www.linkedin.com/jobs/view/4502087670/', 'desenvolvedor backend junior'),
    ('usuario-teste', '4507060227', '[Bayments] Software Engineer Júnior - C#', 'Stone', 'Brazil', '2026-12-29'::date, 'https://www.linkedin.com/jobs/view/4507060227/', 'desenvolvedor backend junior'),
    ('usuario-teste', '4491711155', 'Desenvolvedor Back-end (PHP/Nodejs)', 'Madalozzo Seguros', 'Ponta Grossa, Paraná, Brazil', '2026-11-17'::date, 'https://www.linkedin.com/jobs/view/4491711155/', 'desenvolvedor backend junior'),
    ('usuario-teste', '4496557127', 'Associate Software Engineer, PWD', 'Pismo', 'Greater São Paulo Area', '2026-12-22'::date, 'https://www.linkedin.com/jobs/view/4496557127/', 'desenvolvedor backend junior'),
    ('usuario-teste', '4500202423', 'Desenvolvedor Backend Junior', 'DIGISYSTEM - IT Solutions', 'Brazil', '2026-12-09'::date, 'https://www.linkedin.com/jobs/view/4500202423/', 'desenvolvedor backend junior'),
    ('usuario-teste', '4504590734', 'DESENVOLVEDOR(A) BACKEND JÚNIOR', 'CAST', 'Brazil', '2026-12-21'::date, 'https://www.linkedin.com/jobs/view/4504590734/', 'desenvolvedor backend junior')
ON CONFLICT (usuario_id, job_id) DO NOTHING;
