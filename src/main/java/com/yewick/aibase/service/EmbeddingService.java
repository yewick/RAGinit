package com.yewick.aibase.service;

import org.springframework.ai.deepseek.api.DeepSeekApi;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class EmbeddingService {

    private EmbeddingModel embeddingModel;

    private List<String> docs = List.of(
            "我爱玉溪高鼓楼",
            "街角的饭馆菜很好吃",
            "deepseek开源伟大"
    );

    private List<float[]> vectors;

    public EmbeddingService(EmbeddingModel embeddingModel)
    {
        this.embeddingModel = embeddingModel;
    }

    public String findSim(String message)
    {
        if (vectors == null) {
            vectors = embeddingModel.embed(docs);
        }
        float[] embed = embeddingModel.embed(message);
        double max = -1;
        int index = 0;
        for (int i = 0; i < vectors.size(); i++) {
            double sim = cosineSimlarity(embed, vectors.get(i));
            if(sim > max) {
                max = sim;
                index = i;
            }
        }
        return docs.get(index);
    }

    //余弦相似函数
    private double cosineSimlarity(float[] a, float[] b)
    {
        double dot = 0, na = 0, nb = 0;
        for (int i = 0; i < a.length; i++) {
            dot += a[i] * b[i];
            na += a[i] * a[i];
            nb += b[i] * b[i];
        }
        return dot / (Math.sqrt(na) * Math.sqrt(nb));
    }
}
