package mz.org.csaude.mentoring.workSchedule.rest;

import java.util.Collections;

import android.app.Application;
import android.util.Log;
import android.widget.Toast;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import mz.org.csaude.mentoring.base.service.BaseRestService;
import mz.org.csaude.mentoring.dto.question.QuestionDTO;
import mz.org.csaude.mentoring.listner.rest.RestResponseListener;
import mz.org.csaude.mentoring.model.question.Question;
import mz.org.csaude.mentoring.service.question.QuestionService;
import mz.org.csaude.mentoring.service.question.QuestionServiceImpl;
import mz.org.csaude.mentoring.util.SyncSatus;
import mz.org.csaude.mentoring.util.Utilities;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class QuestionRestService extends BaseRestService {
    public QuestionRestService(Application application) {
        super(application);
    }

    public void restGetQuestions(RestResponseListener<Question> listener){

        Call<List<QuestionDTO>> questionsCall = syncDataService.getAllQuestions();

        questionsCall.enqueue(new Callback<List<QuestionDTO>>() {
            @Override
            public void onResponse(Call<List<QuestionDTO>> call, Response<List<QuestionDTO>> response) {
                if (!response.isSuccessful()) {
                    Log.e("QuestionRestService", "Pedido falhou: HTTP " + response.code() + " " + response.message());
                    listener.doOnRestErrorResponse("HTTP " + response.code() + " " + response.message());
                    return;
                }


                List<QuestionDTO> data = response.body();

                if(Utilities.listHasElements(data)){
                    getServiceExecutor().execute(()-> {
                        try {
                            QuestionService questionService = getApplication().getQuestionService();
                            List<Question> questions = Utilities.parse(data, Question.class);
                            for (Question q : questions) {
                                q.setSyncStatus(SyncSatus.SENT);
                            }
                            questionService.saveOrUpdateQuestionList(questions);
                            listener.doOnResponse(BaseRestService.REQUEST_SUCESS, questions);
                        } catch (SQLException e) {
                            Log.e("QuestionRestService", "Erro ao processar resposta", e);
                            listener.doOnRestErrorResponse(e.getMessage());
                        }
                    });
                } else {
                    listener.doOnResponse(REQUEST_NO_DATA, null);
                }
            }

            @Override
            public void onFailure(Call<List<QuestionDTO>> call, Throwable t) {
                Log.i("QUESTIONS DOWNLOAD --", t.getMessage(), t);
                listener.doOnRestErrorResponse(t.getMessage());
            }
        });

    }

}
