import java.util.ArrayList;
import java.util.List;

/** Cấu trúc Observer theo GoF. */
public class ObserverSample {

    interface Observer {
        void update();
    }

    abstract static class Subject {
        private final List<Observer> observers = new ArrayList<>();

        void attach(Observer o) { observers.add(o); }
        void detach(Observer o) { observers.remove(o); }

        // Không đặt tên notify() vì Object.notify() là final
        void notifyObservers() { observers.forEach(Observer::update); }
    }

    static class ConcreteSubject extends Subject {
        private int state;

        int getState() { return state; }

        void setState(int state) {
            this.state = state;
            notifyObservers();
        }
    }

    static class ConcreteObserver implements Observer {
        private final String name;
        private final ConcreteSubject subject;

        ConcreteObserver(String name, ConcreteSubject subject) {
            this.name = name;
            this.subject = subject;
        }

        @Override
        public void update() { System.out.println(name + " nhận state = " + subject.getState()); }
    }

    public static void main(String[] args) {
        ConcreteSubject subject = new ConcreteSubject();
        Observer a = new ConcreteObserver("A", subject);
        Observer b = new ConcreteObserver("B", subject);
        subject.attach(a);
        subject.attach(b);
        subject.setState(1);
        subject.detach(b);
        subject.setState(2);
    }
}
