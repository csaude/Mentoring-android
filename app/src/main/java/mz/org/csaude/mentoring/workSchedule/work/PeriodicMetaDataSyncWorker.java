package mz.org.csaude.mentoring.workSchedule.work;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.work.ExistingWorkPolicy;
import androidx.work.Worker;
import androidx.work.WorkerParameters;

import mz.org.csaude.mentoring.workSchedule.executor.WorkerScheduleExecutor;

/**
 * Trabalho periódico que dispara a cadeia de sincronização de metadados.
 * Se essa cadeia já estiver a correr, não faz nada.
 */
public class PeriodicMetaDataSyncWorker extends Worker {

    public PeriodicMetaDataSyncWorker(@NonNull Context context, @NonNull WorkerParameters workerParams) {
        super(context, workerParams);
    }

    @NonNull
    @Override
    public Result doWork() {
        WorkerScheduleExecutor.getInstance((android.app.Application) getApplicationContext())
                .runMetaDataSync(ExistingWorkPolicy.KEEP);
        return Result.success();
    }
}
