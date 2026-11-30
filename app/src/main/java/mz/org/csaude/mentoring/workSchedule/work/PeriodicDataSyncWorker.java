package mz.org.csaude.mentoring.workSchedule.work;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.work.ExistingWorkPolicy;
import androidx.work.Worker;
import androidx.work.WorkerParameters;

import mz.org.csaude.mentoring.workSchedule.executor.WorkerScheduleExecutor;

/**
 * Trabalho periódico que dispara a cadeia ordenada de envio de dados
 * (rondas → sessões → mentorias → recursos recomendados → mentorandos → utilizador),
 * a mesma usada em "Sincronizar agora". Se essa cadeia já estiver a correr, não faz nada.
 */
public class PeriodicDataSyncWorker extends Worker {

    public PeriodicDataSyncWorker(@NonNull Context context, @NonNull WorkerParameters workerParams) {
        super(context, workerParams);
    }

    @NonNull
    @Override
    public Result doWork() {
        WorkerScheduleExecutor.getInstance((android.app.Application) getApplicationContext())
                .runDataSync(ExistingWorkPolicy.KEEP);
        return Result.success();
    }
}
