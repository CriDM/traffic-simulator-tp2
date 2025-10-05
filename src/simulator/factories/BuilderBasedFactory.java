package simulator.factories;

import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;

import org.json.JSONObject;

public class BuilderBasedFactory<T> implements Factory<T> {
	private Map<String, Builder<T>> _builders;
	private List<JSONObject> _builders_info;

	public BuilderBasedFactory() {
		// Create a HashMap for _builders, and a LinkedList _builders_info
		_builders = new HashMap<String, Builder<T>>();
		_builders_info = new LinkedList<JSONObject>();
	}

	public BuilderBasedFactory(List<Builder<T>> builders) {
		this();
		// call add_builder(b) for each builder b in builder
		for (Builder<T> b : builders) {
			add_builder(b);
		}
	}

	public void add_builder(Builder<T> b) {

		// add an entry “b.getTag() |−> b” to _builders.
		_builders.put(b.get_type_tag(), b);
		// add b.get_info() to _buildersInfo
		_builders_info.add(b.get_info());
	}

	@Override
	public T create_instance(JSONObject info) {
		if (info == null) {
            throw new IllegalArgumentException("'info' cannot be null");
        }

        String type = info.optString("type", null);
        if (type == null || !_builders.containsKey(type)) {
            throw new IllegalArgumentException("Unrecognized 'info': " + info.toString());
        }

        Builder<T> builder = _builders.get(type);
        JSONObject data = info.has("data") ? info.getJSONObject("data") : new JSONObject();

        T instance = builder.create_instance(data);
        if (instance == null) {
            throw new IllegalArgumentException("Failed to create instance for: " + info.toString());
        }
        return instance;
	}

	@Override
	public List<JSONObject> get_info() {
		return Collections.unmodifiableList(_builders_info);
	}
}