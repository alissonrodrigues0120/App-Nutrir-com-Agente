package com.example.nutriragente.ui.avaliacao

import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.nutriragente.R
import com.example.nutriragente.data.model.Crianca
import com.example.nutriragente.data.model.OrientacaoType
import com.example.nutriragente.data.repository.FormRepository
import com.example.nutriragente.data.repository.CriancaRepository
import com.example.nutriragente.databinding.ScreenResultadosBinding
import com.example.nutriragente.util.setupEdgeToEdge
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch

class ResultadosFragment : Fragment(R.layout.screen_resultados) {

    private var _binding: ScreenResultadosBinding? = null

    

    private val binding get() = _binding!!
    private lateinit var formRepository: FormRepository
    private var criancaAtual: Crianca? = null
    private var userIdAtual: String = ""
    private var childIdAtual: String = ""

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = ScreenResultadosBinding.bind(view) 

        
        // Corrige o alinhamento da tela (status bar e navigation bar)
        setupEdgeToEdge(view)

        val crianca = arguments?.getSerializable("CRIANCA") as? Crianca
        val userId = arguments?.getString("USER_ID") ?: ""
        val childId = arguments?.getString("CHILD_ID") ?: ""
        val formType = arguments?.getString("FORM_TYPE") ?: ""

        criancaAtual = crianca
        userIdAtual = userId
        childIdAtual = childId

        formRepository = FormRepository(userId, childId, formType)

        setupToolbar()
        
        if (crianca != null) {
            exibirDadosAvaliacao(crianca)
            carregarDadosFormulario(formType)
        }

        binding.btnGoToOrientations.setOnClickListener {
            // A tela de Orientações usa uma classificação por idade própria
            // (OrientacaoType), diferente do FormType do formulário de
            // avaliação — por isso é recalculada aqui a partir da idade
            // atual da criança, e enviada com a chave que a
            // OrientacoesFragment realmente lê ("ORIENTACAO_TYPE").
            val orientacaoType = crianca?.let { OrientacaoType.fromIdadeMeses(it.idadeMeses) }
                ?: OrientacaoType.UNDER_6M
            val args = Bundle().apply {
                putString("ORIENTACAO_TYPE", orientacaoType.name)
            }
            findNavController().navigate(R.id.action_resultados_to_orientacoes, args)
        }

        binding.btnAtualizarAvaliacao.setOnClickListener {
            // Reabre o wizard de avaliação já preenchido com os dados atuais
            // da criança, permitindo atualizar peso, altura, idade e refazer
            // o formulário de consumo alimentar. Ao confirmar, o registro
            // existente é atualizado (não é criado um novo).
            val args = Bundle().apply {
                putSerializable("CRIANCA", criancaAtual)
                putString("USER_ID", userIdAtual)
                putString("CHILD_ID", childIdAtual)
            }
            findNavController().navigate(R.id.action_resultados_to_atualizar, args)
        }
    }

    private fun setupToolbar() {
        binding.toolbarResultados.setNavigationOnClickListener {
            findNavController().navigateUp()
        }
    }

    private fun exibirDadosAvaliacao(crianca: Crianca) {
        binding.tvChildNameValue.text = crianca.nome
        binding.tvChildAgeValue.text = "${crianca.idadeMeses} meses"
        binding.tvPhysicalInfo.text = "${crianca.peso}kg | ${crianca.altura}m"
        binding.tvNutritionalStatus.text = crianca.statusNutricional

        when {
            crianca.statusNutricional.contains("Risco de sobrepeso", true) ||
            crianca.statusNutricional.contains("Sobrepeso", true) ||
            crianca.statusNutricional.contains("Obesidade", true) -> {
                binding.cardStatusResult.setCardBackgroundColor(requireContext().getColor(R.color.yellow_alert))
                binding.tvStatusTitle.text = "Atenção!"
                binding.tvStatusDescription.text = "Cuidado! Sua criança está acima do peso adequado para a idade."
                binding.ivDoctorResult.setImageResource(R.drawable.enfermeira_3)
            }
            crianca.statusNutricional.contains("Magreza", true) -> {
                binding.cardStatusResult.setCardBackgroundColor(requireContext().getColor(R.color.pink_alert))
                binding.tvStatusTitle.text = "Atenção!"
                binding.tvStatusDescription.text = "Cuidado! Sua criança está abaixo do peso adequado para a idade."
                binding.ivDoctorResult.setImageResource(R.drawable.enfermeira_3)
            }
            else -> {
                binding.cardStatusResult.setCardBackgroundColor(requireContext().getColor(R.color.teal_700))
                binding.tvStatusTitle.text = "Tudo certo!"
                binding.tvStatusDescription.text = "Sua criança está com eutrofia."
                binding.ivDoctorResult.setImageResource(R.drawable.enfermeira_1)
            }
        }
    }

   private fun carregarDadosFormulario(formType: String) {
        lifecycleScope.launch {
            val form = formRepository.getFormByType(formType).firstOrNull()
            if (form != null) {
                // Passa também o formType para o setupFormRecyclerView
                setupFormRecyclerView(form.responses, formType)
            }
        }
    }

    private fun setupFormRecyclerView(responses: Map<String, String>, formType: String) {
        // Mapeia o Map original transformando a 'key' na pergunta completa
        val respostasTraduzidas = responses.map { (key, answer) ->
            val perguntaCompleta = FormDictionary.getQuestion(key, formType)
            Pair(perguntaCompleta, answer)
        }

        // Passa a lista traduzida para o Adapter
        val adapter = FormResumoAdapter(respostasTraduzidas)
        binding.rvFormResponses.layoutManager = LinearLayoutManager(requireContext())
        binding.rvFormResponses.adapter = adapter
    }


    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
