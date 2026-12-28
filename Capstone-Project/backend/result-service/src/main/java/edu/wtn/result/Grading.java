package edu.wtn.result;


import java.util.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class Grading {
    private final int internalMax;
    private final int externalMax;
    private final double passing;
    private final double externalPassing;
    private final List<Band> bands;

    public Grading(@Value("${portal.grades.internal-max:40}") int internalMax,
        @Value("${portal.grades.external-max:60}") int externalMax,
        @Value("${portal.grades.passing:40}") double passing,
        @Value("${portal.grades.external-passing:35}") double externalPassing,
        @Value("${portal.grades.bands:90:A+:10,80:A:9,70:B+:8,60:B:7,50:C:6,0:D:5}") String scale) {
        if(internalMax<=0 || externalMax<=0 || internalMax>10000 || externalMax>10000
            || !percent(passing) || !percent(externalPassing)) throw new IllegalArgumentException("Invalid grading limits");
        this.internalMax=internalMax;this.externalMax=externalMax;this.passing=passing;this.externalPassing=externalPassing;
        this.bands=Arrays.stream(scale.split(",")).map(value -> {
            var parts=value.strip().split(":");
            if(parts.length!=3 || !parts[1].matches("[A-Za-z0-9+_-]{1,12}")) throw new IllegalArgumentException("Invalid grade band");
            int points=Integer.parseInt(parts[2]);
            double minimum=Double.parseDouble(parts[0]);
            if(!percent(minimum) || points<0 || points>10) throw new IllegalArgumentException("Invalid GPA band");
            return new Band(minimum,parts[1],points);
        }).sorted(Comparator.comparingDouble(Band::minimum).reversed()).toList();
        if(bands.isEmpty() || bands.get(bands.size()-1).minimum()!=0 ||
           bands.stream().map(Band::minimum).distinct().count()!=bands.size()) throw new IllegalArgumentException("Provide distinct grade bands including 0");
    }

    private static boolean percent(double value) { return Double.isFinite(value) && value>=0 && value<=100; }

    Score score(int internal,int external) {
        if(internal<0 || internal>internalMax || external<0 || external>externalMax) {
            throw new InvalidMarksException("Internal marks must be 0–"+internalMax+" and external marks 0–"+externalMax);
        }
        int total=internal+external;
        double percentage=100.0*total/(internalMax+externalMax);
        boolean passed=percentage>=passing && 100.0*external/externalMax>=externalPassing;
        Band band=passed?bands.stream().filter(value -> percentage>=value.minimum()).findFirst().orElseThrow():new Band(0,"F",0);
        return new Score(total,round(percentage),band.grade(),band.points(),passed);
    }

    static double round(double value) { return Math.round(value*100.0)/100.0; }

    static double gpa(List<ExamResult> results) {
        long credits=results.stream().mapToLong(row -> row.credits).sum();
        long weighted=results.stream().mapToLong(row -> (long)row.credits*row.points).sum();
        return credits==0?0:round((double)weighted/credits);
    }

    record Band(double minimum,String grade,int points) {}
    record Score(int total,double percentage,String grade,int points,boolean passed) {}
}
