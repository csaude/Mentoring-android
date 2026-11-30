package mz.org.csaude.mentoring.workSchedule.work.get;

import android.app.Application;
import android.content.Context;

import androidx.annotation.NonNull;
import androidx.work.WorkerParameters;

import java.sql.SQLException;
import java.util.List;

import mz.org.csaude.mentoring.base.worker.BaseWorker;
import mz.org.csaude.mentoring.model.tutor.Tutor;
import mz.org.csaude.mentoring.workSchedule.rest.TutorRestService;

public class GETTutorWorker extends BaseWorker<Tutor> {

    private TutorRestService tutorRestService;

    public GETTutorWorker(@NonNull Context context, @NonNull WorkerParameters workerParams) {
        super(context, workerParams);
    }

    @Override
    protected void doOnStart() {
        this.tutorRestService = new TutorRestService((Application) getApplicationContext());
    }

    @Override
    public void doOnlineSearch(long offset, long limit) throws Exception {
        // Sem utilizador autenticado (ex.: sincronização no arranque, antes do login, ou em segundo plano)
        // não há mentor para actualizar; os dados do mentor são obtidos no login (runPostLoginSync).
        if (getApplication().getAuthenticatedUser() == null || getApplication().getAuthenticatedUser().getEmployee() == null) {
            changeStatusToFinished();
            return;
        }
        try {
            this.tutorRestService.restGetByEmployeeUuid(this);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    protected void doAfterSearch(String flag, List<Tutor> recs) throws Exception {
        changeStatusToFinished();
        doOnFinish();
    }

    @Override
    protected void doOnFinish() {

    }

    @Override
    protected void doSave(List<Tutor> recs) {

    }
}
