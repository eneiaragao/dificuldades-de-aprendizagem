package com.acompanhamento.dificuldades_de_aprendizagem.controller;

import com.acompanhamento.dificuldades_de_aprendizagem.model.Aluno;
import com.acompanhamento.dificuldades_de_aprendizagem.repository.AlunoRepository;
import com.lowagie.text.*;
import com.lowagie.text.pdf.*;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.util.Base64;
import java.util.List;

@RestController
@RequestMapping("/api")
public class AlunoController {

    @Autowired
    private AlunoRepository repository;

    @PostMapping("/alunos")
    public ResponseEntity<Aluno> cadastrarAluno(
            @RequestParam("nome") String nome,
            @RequestParam("turma") String turma,
            @RequestParam(value = "relato", required = false) String relato,
            @RequestParam(value = "foto", required = false) MultipartFile foto) throws IOException {

        Aluno aluno = new Aluno();
        aluno.setNome(nome);
        aluno.setTurma(turma);
        aluno.setRelato(relato);

        if (foto != null && !foto.isEmpty()) {
            String base64Foto = Base64.getEncoder().encodeToString(foto.getBytes());
            aluno.setFoto("data:" + foto.getContentType() + ";base64," + base64Foto);
        }

        return ResponseEntity.ok(repository.save(aluno));
    }

    @GetMapping("/turmas")
    public List<String> obterTurmas() {
        return repository.findDistinctTurmas();
    }

    @GetMapping("/alunos/{turma}")
    public List<Aluno> obterAlunosPorTurma(@PathVariable String turma) {
        return repository.findByTurmaIgnoreCase(turma);
    }

    // Deletar aluno
    @DeleteMapping("/alunos/{id}")
    public ResponseEntity<Void> deletarAluno(@PathVariable Long id) {
        if (!repository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        
        repository.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    // Atualiza o relato
    @PutMapping("/alunos/{id}/relato")
    public ResponseEntity<Aluno> atualizarRelato(
            @PathVariable Long id, 
            @RequestBody String novoRelato) {
        
        return repository.findById(id).map(aluno -> {
            aluno.setRelato(novoRelato);
            return ResponseEntity.ok(repository.save(aluno));
        }).orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/pdf/{turma}")
    public void gerarPdfTurma(@PathVariable String turma, HttpServletResponse response) throws IOException {
        List<Aluno> alunos = repository.findByTurmaIgnoreCase(turma);

        response.setContentType("application/pdf");
        response.setHeader("Content-Disposition", "inline; filename=Relatorio_Turma_" + turma + ".pdf");

        // Aumentei a margem superior (55) e inferior (45) para o texto respeitar os desenhos da imagem
        Document document = new Document(PageSize.A4, 45, 45, 55, 45);
        PdfWriter writer = PdfWriter.getInstance(document, response.getOutputStream());

        // Ativa o evento que desenha a imagem lúdica de fundo
        writer.setPageEvent(new FundoPdfEvent());

        document.open();

        // SUAS CORES E FONTES MANTIDAS:
        java.awt.Color azulEscuro = new java.awt.Color(0, 86, 179); // #0056b3
        java.awt.Color cinzaClaro = new java.awt.Color(244, 244, 249); // #f4f4f9
        java.awt.Color textoEscuro = new java.awt.Color(51, 51, 51); // #333333

        Font fontTitulo = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 22, azulEscuro);
        Font fontNomeAluno = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 12, azulEscuro);
        Font fontTextoNormal = FontFactory.getFont(FontFactory.HELVETICA, 10, textoEscuro);

        // Título Principal com espaçamento inicial para fugir do topo lúdico
        Paragraph titulo = new Paragraph("Acompanhamento Pedagógico - Turma: " + turma, fontTitulo);
        titulo.setAlignment(Element.ALIGN_CENTER);
        titulo.setSpacingBefore(15);
        titulo.setSpacingAfter(25);
        document.add(titulo);

        if (alunos.isEmpty()) {
            document.add(new Paragraph("Nenhum aluno cadastrado nesta turma.", fontTextoNormal));
        } else {
            for (Aluno aluno : alunos) {
                PdfPTable table = new PdfPTable(2);
                table.setWidthPercentage(100);
                table.setWidths(new float[]{1.2f, 4f});
                table.setSpacingAfter(15);

                // Célula da Foto do Aluno
                PdfPCell cellFoto;
                if (aluno.getFoto() != null) {
                    try {
                        String base64Data = aluno.getFoto().split(",")[1];
                        byte[] imgBytes = Base64.getDecoder().decode(base64Data);
                        Image img = Image.getInstance(imgBytes);
                        img.scaleToFit(90, 90);
                        cellFoto = new PdfPCell(img);
                    } catch (Exception e) {
                        cellFoto = new PdfPCell(new Paragraph("[Erro na Imagem]", fontTextoNormal));
                    }
                } else {
                    cellFoto = new PdfPCell(new Paragraph("Sem Foto", fontTextoNormal));
                }
                cellFoto.setHorizontalAlignment(Element.ALIGN_CENTER);
                cellFoto.setVerticalAlignment(Element.ALIGN_MIDDLE);
                cellFoto.setPadding(5);
                cellFoto.setBackgroundColor(java.awt.Color.WHITE); // Fundo branco na foto para destacar
                cellFoto.setBorderColor(azulEscuro);
                table.addCell(cellFoto);

                // Célula dos Dados e Relato
                PdfPCell cellDados = new PdfPCell();
                cellDados.setPadding(10);
                cellDados.setBorderColor(azulEscuro);
                cellDados.setBackgroundColor(java.awt.Color.WHITE); // Fundo branco no texto para não misturar com o papel de parede
                
                Paragraph pNome = new Paragraph(aluno.getNome(), fontNomeAluno);
                pNome.setSpacingAfter(5);
                cellDados.addElement(pNome);
                
                Paragraph pRelato = new Paragraph("Relato: " + (aluno.getRelato() != null ? aluno.getRelato() : "Sem observações."), fontTextoNormal);
                pRelato.setLeading(14); // Melhora o espaçamento de leitura do relato
                cellDados.addElement(pRelato);

                table.addCell(cellDados);
                document.add(table);
            }
        }
        document.close();
    }

    // --- CLASSE DO EVENTO PARA DESIGN DO PLANO DE FUNDO ---
    private static class FundoPdfEvent extends PdfPageEventHelper {
        @Override
        public void onStartPage(PdfWriter writer, Document document) {
            try {
                // Busca a imagem enviada dentro de src/main/resources/static/
                InputStream is = getClass().getResourceAsStream("/static/fundo_pdf.png");
                if (is != null) {
                    byte[] bytes = is.readAllBytes();
                    Image imgFundo = Image.getInstance(bytes);
                    
                    // Configura para ocupar a folha A4 inteira em background
                    imgFundo.setAbsolutePosition(0, 0);
                    imgFundo.scaleAbsolute(PageSize.A4.getWidth(), PageSize.A4.getHeight());
                    
                    // Adiciona abaixo do texto
                    writer.getDirectContentUnder().addImage(imgFundo);
                }
            } catch (Exception e) {
                System.err.println("Erro ao carregar imagem de fundo do PDF: " + e.getMessage());
            }
        }
    }
}