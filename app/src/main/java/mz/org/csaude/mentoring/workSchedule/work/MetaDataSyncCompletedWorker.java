package mz.org.csaude.mentoring.workSchedule.work;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.work.Worker;
import androidx.work.WorkerParameters;

import mz.org.csaude.mentoring.base.application.MentoringApplication;

/**
 * Último passo da cadeia de metadados: só corre se todos os passos anteriores tiverem sucesso,
 * e regista a hora da última sincronização completa.
 */
public class MetaDataSyncCompletedWorker extends Worker {

    public MetaDataSyncCompletedWorker(@NonNull Context context, @NonNull WorkerParameters workerParams) {
        super(context, workerParams);
    }

    @NonNull
    @Override
    public Result doWork() {
        ((MentoringApplication) getApplicationContext()).saveLastMetaDataSyncTime(System.currentTimeMillis());
        return Result.success();
    }
}
