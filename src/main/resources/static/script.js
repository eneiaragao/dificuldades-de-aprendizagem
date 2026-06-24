document.addEventListener('DOMContentLoaded', () => {
    const formCadastro = document.getElementById('formCadastro');
    const selectTurma = document.getElementById('selectTurma');
    const btnFiltrar = document.getElementById('btnFiltrar');
    const btnGerarPDF = document.getElementById('btnGerarPDF');
    const listaAlunos = document.getElementById('listaAlunos');

    // Carregar a lista de turmas no select
    async function carregarTurmas() {
        try {
            const res = await fetch('/api/turmas');
            const turmas = await res.json();
            selectTurma.innerHTML = '<option value="">Selecione uma turma...</option>';
            turmas.forEach(turma => {
                const option = document.createElement('option');
                option.value = turma;
                option.textContent = turma;
                option.className = "format-text";
                selectTurma.appendChild(option);
            });
        } catch (error) {
            console.error("Erro ao carregar turmas:", error);
        }
    }

    // Enviar formulário de cadastro
    formCadastro.addEventListener('submit', async (e) => {
        e.preventDefault();
        const formData = new FormData(formCadastro);

        const res = await fetch('/api/alunos', {
            method: 'POST',
            body: formData
        });

        if (res.ok) {
            alert('Aluno cadastrado com sucesso!');
            formCadastro.reset();
            carregarTurmas();
        } else {
            alert('Erro ao cadastrar aluno.');
        }
    });

    // Filtrar e exibir alunos por turma
    btnFiltrar.addEventListener('click', async () => {
        const turmaSelecionada = selectTurma.value;
        if (!turmaSelecionada) return alert('Selecione uma turma primeiro!');

        const res = await fetch(`/api/alunos/${encodeURIComponent(turmaSelecionada)}`);
        const alunos = await res.json();

        listaAlunos.innerHTML = '';
        if (alunos.length === 0) {
            listaAlunos.innerHTML = '<p>Nenhum aluno encontrado para esta turma.</p>';
            return;
        }

        // Renderiza os cards na tela
        alunos.forEach(aluno => {
            const card = document.createElement('div');
            card.className = 'card-aluno';

            const fotoSrc = aluno.foto ? aluno.foto : '/sem-foto.png';
            
            card.innerHTML = `
                <img src="${fotoSrc}" alt="Foto de ${aluno.nome}">
                <h3>${aluno.nome}</h3>
                <p><strong>Turma:</strong> ${aluno.turma}</p>
                
                <div class="relato-container" id="container-relato-${aluno.id}">
                    <p><strong>Relato:</strong> <span class="texto-relato">${aluno.relato || 'Sem observações.'}</span></p>
                </div>

                <div style="display: flex; gap: 5px; margin-top: 10px;">
                    <button class="btn-editar-relato" data-id="${aluno.id}" style="background-color: #ffc107; color: #212529; flex: 1; border: none; padding: 8px; cursor: pointer; border-radius: 4px; font-weight: bold;">✏️ Editar Relato</button>
                    <button class="btn-deletar" data-id="${aluno.id}" style="background-color: #dc3545; color: white; border: none; padding: 8px; cursor: pointer; border-radius: 4px;">❌ Excluir</button>
                </div>
            `;
            listaAlunos.appendChild(card);
        });

        // --- LÓGICA DE EDIÇÃO DO RELATO ---
        const botoesEditar = listaAlunos.querySelectorAll('.btn-editar-relato');
        botoesEditar.forEach(botao => {
            botao.addEventListener('click', (e) => {
                const idAluno = e.currentTarget.getAttribute('data-id');
                const containerRelato = document.getElementById(`container-relato-${idAluno}`);
                
                const textoAtualSpan = containerRelato.querySelector('.texto-relato');
                const textoAtual = textoAtualSpan.textContent === 'Sem observações.' ? '' : textoAtualSpan.textContent;

                containerRelato.innerHTML = `
                    <label style="font-size: 12px; font-weight: bold; display:block; margin-bottom:4px;">Atualizar Conteúdo:</label>
                    <textarea class="textarea-edicao" rows="4" style="width: 100%; box-sizing: border-box; padding: 5px; border: 1px solid #ffc107; border-radius: 4px;">${textoAtual}</textarea>
                    <div style="display: flex; gap: 5px; margin-top: 5px;">
                        <button class="btn-salvar-relato" style="background-color: #28a745; color: white; border: none; padding: 5px 10px; cursor: pointer; border-radius: 4px; font-size: 12px;">Gravar</button>
                        <button class="btn-cancelar-relato" style="background-color: #6c757d; color: white; border: none; padding: 5px 10px; cursor: pointer; border-radius: 4px; font-size: 12px;">Cancelar</button>
                    </div>
                `;

                // Cancelar Edição
                containerRelato.querySelector('.btn-cancelar-relato').addEventListener('click', () => {
                    btnFiltrar.click();
                });

                // Gravar Edição
                containerRelato.querySelector('.btn-salvar-relato').addEventListener('click', async () => {
                    const novoConteudo = containerRelato.querySelector('.textarea-edicao').value;

                    const response = await fetch(`/api/alunos/${idAluno}/relato`, {
                        method: 'PUT',
                        headers: {
                            'Content-Type': 'text/plain'
                        },
                        body: novoConteudo
                    });

                    if (response.ok) {
                        alert('Relato updated com sucesso!');
                        btnFiltrar.click();
                    } else {
                        alert('Erro ao atualizar o relato.');
                    }
                });
            });
        });

        // --- LÓGICA DE EXCLUSÃO (Garantida com currentTarget) ---
        const botoesDeletar = listaAlunos.querySelectorAll('.btn-deletar');
        botoesDeletar.forEach(botao => {
            botao.addEventListener('click', async (e) => {
                const idAluno = e.currentTarget.getAttribute('data-id');
                
                if (confirm('Tem certeza que deseja excluir este aluno?')) {
                    const res = await fetch(`/api/alunos/${idAluno}`, {
                        method: 'DELETE'
                    });

                    if (res.ok) {
                        alert('Aluno excluído com sucesso!');
                        btnFiltrar.click();
                        carregarTurmas();
                    } else {
                        alert('O servidor recusou a exclusão. Status: ' + res.status);
                    }
                }
            });
        });

    }); // Agora sim, fim do escopo do btnFiltrar de forma correta

    // Baixar relatório em PDF da turma
    btnGerarPDF.addEventListener('click', () => {
        const turmaSelecionada = selectTurma.value;
        if (!turmaSelecionada) return alert('Selecione uma turma para gerar o PDF!');
        
        window.open(`/api/pdf/${encodeURIComponent(turmaSelecionada)}`, '_blank');
    });

    // Inicializa carregando as turmas
    carregarTurmas();
});